package br.com.meubarbeiro.meubarbeiro.restController;

import br.com.meubarbeiro.meubarbeiro.business.CPFBusiness;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
   import org.springframework.web.bind.annotation.RestController;

@RestController
public class CPFController {

    private final CPFBusiness cpfBusiness;

    public CPFController(CPFBusiness cpfBusiness){
        this.cpfBusiness = cpfBusiness;
    }

    @GetMapping("/cpf")
    public String validaCPF(@RequestBody String cpf){
        return cpfBusiness.vaidar(cpf);
    }
}
