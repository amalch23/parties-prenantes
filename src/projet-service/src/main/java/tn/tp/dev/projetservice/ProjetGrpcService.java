package tn.tp.dev.projetservice;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import tn.tp.dev.grpc.ProjetRequest;
import tn.tp.dev.grpc.ProjetResponse;
import tn.tp.dev.grpc.ProjetServiceGrpc;

import java.util.Map;

@GrpcService
public class ProjetGrpcService extends ProjetServiceGrpc.ProjetServiceImplBase {

    private record Projet(String nom, boolean actif) {
    }

    private static final Map<String, Projet> PROJETS = Map.of(
            "P1", new Projet("Application Mobile", true),
            "P2", new Projet("Site Web", true),
            "P3", new Projet("Ancien Portail", false));

    @Override
    public void verifierProjet(ProjetRequest request, StreamObserver<ProjetResponse> response) {
        Projet projet = PROJETS.getOrDefault(request.getId(), new Projet("Inconnu", false));
        response.onNext(ProjetResponse.newBuilder()
                .setId(request.getId()).setNom(projet.nom()).setActif(projet.actif()).build());
        response.onCompleted();
    }
}
