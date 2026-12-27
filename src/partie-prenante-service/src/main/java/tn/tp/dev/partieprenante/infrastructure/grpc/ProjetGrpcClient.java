package tn.tp.dev.partieprenante.infrastructure.grpc;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.util.concurrent.TimeUnit;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import tn.tp.dev.grpc.ProjetRequest;
import tn.tp.dev.grpc.ProjetServiceGrpc;
import tn.tp.dev.partieprenante.application.ContextUnavailableException;
import tn.tp.dev.partieprenante.domain.ProjetChecker;

@Component
public class ProjetGrpcClient implements ProjetChecker {

    @GrpcClient("projet-service")
    private ProjetServiceGrpc.ProjetServiceBlockingStub stub;

    @Override
    @CircuitBreaker(name = "projet", fallbackMethod = "unavailable")
    public boolean estActif(String projetId) {
        return stub.withDeadlineAfter(2, TimeUnit.SECONDS)
                .verifierProjet(ProjetRequest.newBuilder().setId(projetId).build())
                .getActif();
    }

    private boolean unavailable(String projetId, Throwable cause) {
        throw new ContextUnavailableException("Projet", cause);
    }
}
