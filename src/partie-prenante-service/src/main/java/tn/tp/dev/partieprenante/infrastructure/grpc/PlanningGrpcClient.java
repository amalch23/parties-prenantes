package tn.tp.dev.partieprenante.infrastructure.grpc;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.util.concurrent.TimeUnit;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import tn.tp.dev.grpc.planning.AvancementRequest;
import tn.tp.dev.grpc.planning.AvancementResponse;
import tn.tp.dev.grpc.planning.PlanningServiceGrpc;
import tn.tp.dev.partieprenante.application.ContextUnavailableException;
import tn.tp.dev.partieprenante.application.PlanningContext;

@Component
public class PlanningGrpcClient implements PlanningContext {

    @GrpcClient("planning-service")
    private PlanningServiceGrpc.PlanningServiceBlockingStub stub;

    @Override
    @CircuitBreaker(name = "planning", fallbackMethod = "unavailable")
    public Avancement avancement(String projetId) {
        AvancementResponse response = stub.withDeadlineAfter(2, TimeUnit.SECONDS)
                .consulterAvancement(AvancementRequest.newBuilder().setProjetId(projetId).build());
        return new Avancement(response.getPourcentage(), response.getJalonsList().stream()
                .map(j -> new Jalon(j.getNom(), j.getDate(), j.getAtteint())).toList());
    }

    private Avancement unavailable(String projetId, Throwable cause) {
        throw new ContextUnavailableException("Planning", cause);
    }
}
