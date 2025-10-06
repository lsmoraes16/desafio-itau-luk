package br.com.luk.desafioitau.transacao;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;


@RestController
@RequestMapping(value = "/transacao")
@Slf4j
public record TransacaoController( TransacaoRepository transacaoRepository) {


    @PostMapping
    public ResponseEntity adicionar(@RequestBody TransacaoRequest transacaoRequest) {
        log.info("Adicionando transacao");

        //responsável por avaliar os requisitos e validar a transação

        try {
            validarTransacao(transacaoRequest);
            transacaoRepository.add(transacaoRequest);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (IllegalArgumentException illegalArgumentException) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }


    @DeleteMapping
    public ResponseEntity limpar(){
        log.info("Limpando Transacoes");
        transacaoRepository.limpar();
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    //Mensagens de erro caso algo ocorra errado na validação.
    private void validarTransacao(TransacaoRequest transacaoRequest) {

        //se valor da transacao for igual a 0
        if (transacaoRequest.getValor().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor da transacao inválido!");
        }

        //se transacao for depois do momento atual
        if (transacaoRequest.getDataHora().isAfter(OffsetDateTime.now())) {
            throw new IllegalArgumentException("Data da transação inválida!");
        }
    }

}
