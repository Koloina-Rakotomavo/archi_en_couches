package com.example.banque.service;

import com.example.banque.model.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.sql.Date;
import java.time.LocalDate;
import java.util.Objects;
import java.util.List;
import java.util.stream.Collectors;

/** Modifications transactionnelles : on conserve les relations JPA existantes. */
@Service
public class MvcBanqueService {
    private final TypeProduitService types;
    private final ProduitBancaireService produits;
    private final OperationService operations;
    private final ClientBancaireService clients;

    public MvcBanqueService(TypeProduitService types, ProduitBancaireService produits,
                            OperationService operations, ClientBancaireService clients) {
        this.types = types;
        this.produits = produits;
        this.operations = operations;
        this.clients = clients;
    }

    @Transactional
    public void saveType(Long id, String intitule, float taux, float cotisation) {
        TypeProduit t = id == null ? new TypeProduit() : types.getTypeProduitById(id);
        t.setIntitule(intitule.trim());
        t.setTauxInteretAgios(taux);
        t.setCotisationCarte(cotisation);
        if (id == null) types.createTypeProduit(t);
        else types.updateTypeProduit(t);
    }

    @Transactional
    public void deleteType(Long id) {
        if (!types.getTypeProduitById(id).getProduitsBancaires().isEmpty())
            throw new IllegalArgumentException("Ce type est utilisé par des comptes. Réaffectez-les avant suppression.");
        types.deleteTypeProduitById(id);
    }

    @Transactional(readOnly = true)
    public List<String> autocomplete(String prefix) {
        if (prefix == null || prefix.trim().length() < 2) return List.of();
        return produits.findByNumeroCompteStartingWithIgnoreCase(prefix.trim()).stream()
                .limit(30)
                .map(p -> p.getNumeroCompte() + " (" + p.getClientBancaire().getPersonnes().stream()
                        .map(Personne::nomComplet).collect(Collectors.joining(" - ")) + ")")
                .toList();
    }

    @Transactional
    public void saveOperation(Long id, Long compteId, LocalDate date, String libelle, float montant, String type) {
        ProduitBancaire p = produits.getProduitBancaireById(compteId);
        Operation op = id == null ? new Operation() : operations.getOperationById(id);
        if (id == null) op.setProduitBancaire(p);
        else if (!Objects.equals(op.getProduitBancaire().getId(), compteId))
            throw new IllegalArgumentException("Cette opération appartient à un autre compte.");
        op.setDateOperation(Date.valueOf(date));
        op.setLibelle(libelle);
        op.setMontant(montant);
        op.setType(type.trim());
        if (id == null) operations.createOperation(op);
        else operations.updateOperation(op);
    }

    @Transactional
    public Long deleteOperation(Long id) {
        Operation op = operations.getOperationById(id);
        Long compteId = op.getProduitBancaire().getId();
        operations.deleteOperationById(id);
        return compteId;
    }

    @Transactional
    public void saveProduit(Long id, String numero, float solde, Long typeId, Long clientId) {
        ProduitBancaire p = id == null ? new ProduitBancaire() : produits.getProduitBancaireById(id);
        ProduitBancaire autre = produits.findFirstByNumeroCompteIgnoreCase(numero.trim());
        if (autre != null && !Objects.equals(autre.getId(), id))
            throw new IllegalArgumentException("Ce numéro de compte existe déjà.");
        p.setNumeroCompte(numero.trim());
        p.setSolde_courant(solde);
        p.setTypeProduit(types.getTypeProduitById(typeId));
        ClientBancaire client = clients.getClientBancaireById(clientId);
        if (p.getClientBancaire() == null || !Objects.equals(p.getClientBancaire().getId(), clientId))
            p.setClientBancaire(client);
        if (id == null) produits.createProduitBancaire(p);
        else produits.updateProduitBancaire(p);
    }

    @Transactional
    public void deleteProduit(Long id) {
        // La composition existante supprime aussi les opérations : confirmation dans la vue.
        produits.deleteProduitBancaireById(id);
    }
}
