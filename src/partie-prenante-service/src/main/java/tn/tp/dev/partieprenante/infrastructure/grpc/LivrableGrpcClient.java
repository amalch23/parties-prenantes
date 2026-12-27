package tn.tp.dev.partieprenante.infrastructure.grpc;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;
import tn.tp.dev.grpc.livrable.LivrableServiceGrpc;
import tn.tp.dev.grpc.livrable.LivrablesRequest;
import tn.tp.dev.grpc.livrable.ValidationRequest;
import tn.tp.dev.grpc.livrable.ValidationResponse;
import tn.tp.dev.partieprenante.application.ContextUnavailableException;
import tn.tp.dev.partieprenante.application.LivrableContext;

@Component
public class LivrableGrpcClient implements LivrableContext {

    @GrpcClient("livrable-service")
    private LivrableServiceGrpc.LivrableServiceBlockingStub stub;

    @Override
    @CircuitBreaker(name = "livrable", fallbackMethod = "listUnavailable")
    public List<Livrable> lister(String projetId) {
        return stub.withDeadlineAfter(2, TimeUnit.SECONDS)
                .listerLivrables(LivrablesRequest.newBuilder().setProjetId(projetId).build())
                .getLivrablesList().stream().map(LivrableGrpcClient::translate).toList();
    }

    @Override
    @CircuitBreaker(name = "livrable", fallbackMethod = "validationUnavailable")
    public Optional<Livrable> valider(String projetId, String livrableId, String partiePrenanteId) {
        ValidationResponse response = stub.withDeadlineAfter(2, TimeUnit.SECONDS)
                .validerLivrable(ValidationRequest.newBuilder().setProjetId(projetId).setLivrableId(livrableId)
                        .setPartiePrenanteId(partiePrenanteId).build());
        return response.getTrouve() ? Optional.of(translate(response.getLivrable())) : Optional.empty();
    }

    private static Livrable translate(tn.tp.dev.grpc.livrable.Livrable livrable) {
        return new Livrable(livrable.getId(), livrable.getNom(), livrable.getValide());
    }

    private List<Livrable> listUnavailable(String projetId, Throwable cause) {
        throw new ContextUnavailableException("Livrable", cause);
    }

    private Optional<Livrable> validationUnavailable(String projetId, String livrableId, String partiePrenanteId,
                                                     Throwable cause) {
        throw new ContextUnavailableException("Livrable", cause);
    }
}
