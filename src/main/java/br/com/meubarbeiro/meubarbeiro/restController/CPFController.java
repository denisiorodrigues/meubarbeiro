package br.com.meubarbeiro.meubarbeiro.restController;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CPFController {

    // Exemplo: GET http://localhost:8080/cpf?cpf=12345678909
//    @GetMapping("/cpf")
//    public String validaCPF(@RequestParam String cpf){
//        return "CPF validado";
//    }

    @GetMapping("")
    public String validaCPF(){
        return "CPF validado 2";
    }
}
