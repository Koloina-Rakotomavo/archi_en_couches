package com.example.banque.mvcControllers;

import com.example.banque.model.TypeProduit;
import com.example.banque.service.TypeProduitService;
import com.example.banque.service.MvcBanqueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TypeProduitController {
    private final TypeProduitService types;
    private final MvcBanqueService mvc;

    public TypeProduitController(TypeProduitService types, MvcBanqueService mvc) {
        this.types = types;
        this.mvc = mvc;
    }

    @GetMapping("/typeProduit")
    public String listTypeProduit(Model model) {
        model.addAttribute("listeTypeProduit", types.getAllTypeProduit());
        return "LesTypeProduit/typeProduit";
    }

    @GetMapping({"/typeProduit/edit", "/typeProduit/edit/{id}"})
    public String editTypeProduitForm(@PathVariable(required = false) Long id, Model model) {
        model.addAttribute("typeProduit", id == null ? new TypeProduit() : types.getTypeProduitById(id));
        return "LesTypeProduit/edit_typeProduit";
    }

    @PostMapping("/typeProduit/save/")
    public String save(@RequestParam(required = false) Long id, @RequestParam String intitule,
                       @RequestParam float tauxInteretAgios, @RequestParam float cotisationCarte) {
        mvc.saveType(id, intitule, tauxInteretAgios, cotisationCarte);
        return "redirect:/typeProduit";
    }

    @PostMapping("/typeProduit/delete/{id}")
    public String deleteTypeProduit(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            mvc.deleteType(id);
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/typeProduit";
    }
}
