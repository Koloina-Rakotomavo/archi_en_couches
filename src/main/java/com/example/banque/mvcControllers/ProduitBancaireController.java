package com.example.banque.mvcControllers;

import com.example.banque.model.ProduitBancaire;
import com.example.banque.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProduitBancaireController {
    private final ProduitBancaireService produits;
    private final TypeProduitService types;
    private final ClientBancaireService clients;
    private final MvcBanqueService mvc;

    public ProduitBancaireController(ProduitBancaireService produits, TypeProduitService types,
                                    ClientBancaireService clients, MvcBanqueService mvc) {
        this.produits = produits;
        this.types = types;
        this.clients = clients;
        this.mvc = mvc;
    }

    @GetMapping("/produitBancaire")
    public String liste(Model model) {
        model.addAttribute("listeProduitBancaire", produits.getAllProduitBancaire());
        return "LesProduitsBancaires/produitBancaire";
    }

    @GetMapping({"/produitBancaire/edit", "/produitBancaire/edit/{id}"})
    public String edit(@PathVariable(required = false) Long id, Model model) {
        ProduitBancaire p = id == null ? new ProduitBancaire() : produits.getProduitBancaireById(id);
        model.addAttribute("produitBancaire", p);
        model.addAttribute("listeTypeProduit", types.getAllTypeProduit());
        model.addAttribute("listeClientBancaire", clients.getAllClientBancaire());
        return "LesProduitsBancaires/edit_produitBancaire";
    }

    @PostMapping("/produitBancaire/save/")
    public String save(@RequestParam(required = false) Long id, @RequestParam String numeroCompte,
                       @RequestParam float solde, @RequestParam Long typeId, @RequestParam Long clientId,
                       RedirectAttributes redirect) {
        try {
            mvc.saveProduit(id, numeroCompte, solde, typeId, clientId);
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("erreur", ex.getMessage());
            return "redirect:/produitBancaire/edit" + (id == null ? "" : "/" + id);
        }
        return "redirect:/produitBancaire";
    }

    @GetMapping("/produitBancaire/details/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("produitBancaire", produits.getProduitBancaireById(id));
        return "LesProduitsBancaires/details_produitBancaire";
    }

    @PostMapping("/produitBancaire/delete/{id}")
    public String delete(@PathVariable Long id) {
        mvc.deleteProduit(id);
        return "redirect:/produitBancaire";
    }
}
