package com.example.banque.mvcControllers;

import com.example.banque.model.*;
import com.example.banque.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.util.List;

@Controller
public class OperationController {
    private final OperationService operations;
    private final ProduitBancaireService produits;
    private final MvcBanqueService mvc;

    public OperationController(OperationService operations, ProduitBancaireService produits, MvcBanqueService mvc) {
        this.operations = operations;
        this.produits = produits;
        this.mvc = mvc;
    }

    @GetMapping("/operation")
    public String loadPageOperation(@RequestParam(required = false) Long produitBancaireId, Model model) {
        model.addAttribute("listeProduitBancaire", produits.getAllProduitBancaire());
        if (produitBancaireId != null) {
            model.addAttribute("produitBancaire", produits.getProduitBancaireById(produitBancaireId));
            model.addAttribute("listeOperation", operations.findAllByProduitBancaireIdOrderByDateOperationDesc(produitBancaireId));
        }
        return "LesOperation/operation";
    }

    @PostMapping("/operation/loadOperation")
    public String loadOperation(@RequestParam Long produitBancaireId) {
        return retour(produitBancaireId);
    }

    @GetMapping("/operation/listeNumeroCompteAutocomplete")
    @ResponseBody
    public List<String> listeNumeroCompteAutocomplete(@RequestParam(defaultValue = "") String term) {
        return mvc.autocomplete(term);
    }

    @PostMapping("/operation/loadOperationAutocomplete")
    public String loadOperationAutocomplete(@RequestParam String numeroCompteAutocomplete, RedirectAttributes redirect) {
        String numero = numeroCompteAutocomplete.split("\\(", 2)[0].trim();
        ProduitBancaire p = produits.findFirstByNumeroCompteIgnoreCase(numero);
        if (p == null) {
            redirect.addFlashAttribute("erreur", "Numéro de compte inexistant : " + numero);
            return "redirect:/operation";
        }
        return retour(p.getId());
    }

    @GetMapping({"/operation/edit", "/operation/edit/{id}"})
    public String editOperation(@PathVariable(required = false) Long id,
                                @RequestParam(required = false) Long produitBancaireId, Model model) {
        if (id == null && produitBancaireId == null) return "redirect:/operation";
        Operation op = id == null ? new Operation() : operations.getOperationById(id);
        ProduitBancaire p = id == null ? produits.getProduitBancaireById(produitBancaireId) : op.getProduitBancaire();
        model.addAttribute("operation", op);
        model.addAttribute("produitBancaire", p);
        model.addAttribute("dateSaisie", op.getDateOperation() == null ? LocalDate.now().toString() : op.getDateOperation().toString());
        return "LesOperation/edit_operation";
    }

    @PostMapping("/operation/save/")
    public String saveOperation(@RequestParam(required = false) Long id, @RequestParam Long produitBancaireId,
                                @RequestParam String dateOperation, @RequestParam String libelle,
                                @RequestParam float montant, @RequestParam String type) {
        mvc.saveOperation(id, produitBancaireId, LocalDate.parse(dateOperation), libelle, montant, type);
        return retour(produitBancaireId);
    }

    @PostMapping("/operation/delete/{id}")
    public String deleteOperation(@PathVariable Long id) {
        return retour(mvc.deleteOperation(id));
    }

    @GetMapping("/operation/details/{id}")
    public String detailsOperationForm(@PathVariable Long id, Model model) {
        model.addAttribute("operation", operations.getOperationById(id));
        return "LesOperation/details_operation";
    }

    private String retour(Long compteId) {
        return "redirect:/operation?produitBancaireId=" + compteId;
    }
}
