package tn.tp.dev.projetservice;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import tn.tp.dev.grpc.livrable.*;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

@GrpcService
public class LivrableGrpcService extends LivrableServiceGrpc.LivrableServiceImplBase {

    private final Map<String, Map<String, Livrable>> byProjet = new ConcurrentHashMap<>(Map.of(
            "P1", livrables("Cahier des charges", "Prototype", "Guide utilisateur"),
            "P2", livrables("Maquettes")));

    private static Map<String, Livrable> livrables(String... names) {
        Map<String, Livrable> livrables = new ConcurrentHashMap<>();
        for (int i = 0; i < names.length; i++) {
            String id = "L" + (i + 1);
            livrables.put(id, Livrable.newBuilder().setId(id).setNom(names[i]).build());
        }
        return livrables;
    }

    private Map<String, Livrable> ofProjet(String projetId) {
        return byProjet.getOrDefault(projetId, Map.of());
    }

    @Override
    public void listerLivrables(LivrablesRequest request, StreamObserver<LivrablesResponse> response) {
        response.onNext(LivrablesResponse.newBuilder()
                .addAllLivrables(new TreeMap<>(ofProjet(request.getProjetId())).values()).build());
        response.onCompleted();
    }

    @Override
    public void validerLivrable(ValidationRequest request, StreamObserver<ValidationResponse> response) {
        Map<String, Livrable> livrables = ofProjet(request.getProjetId());
        ValidationResponse.Builder result = ValidationResponse.newBuilder();
        if (livrables.containsKey(request.getLivrableId())) {
            result.setTrouve(true).setLivrable(livrables.computeIfPresent(request.getLivrableId(),
                    (id, livrable) -> livrable.toBuilder().setValide(true).build()));
        }
        response.onNext(result.build());
        response.onCompleted();
    }
}
