package com.eazybytes.accounts.functions;

import com.eazybytes.accounts.service.IAccontsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

@Slf4j
@Configuration
public class AccountsFunctions {


    @Bean
    public Consumer<Long> updateCommunication(IAccontsService accountsService) {
        return accountNumber -> {
            log.info("Updating Communication status for the account number : " + accountNumber.toString());
            accountsService.updateCommunicationStatus(accountNumber);
        } ;
    }
}
