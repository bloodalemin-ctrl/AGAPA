package com.escom.agpaa.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/** Habilita @Async: los correos se envían en segundo plano y no frenan la respuesta HTTP. */
@Configuration
@EnableAsync
public class AsyncConfig {
}
