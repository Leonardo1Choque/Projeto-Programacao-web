package br.com.mine.mineracao.controller;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PaginaInicialController {
    @GetMapping("/")
    public String inicio() { return "index"; }
}
