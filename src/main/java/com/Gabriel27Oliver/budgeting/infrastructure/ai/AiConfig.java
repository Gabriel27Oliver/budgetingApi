package com.Gabriel27Oliver.budgeting.infrastructure.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class AiConfig {

    @Bean
    ChatClient budgetingChatClient(ChatClient.Builder builder, VoiceAssistentTools voiceAssistentTools) {
        return builder
                .defaultSystem("""
                        Você é um assistente financeiro por voz de um aplicativo de orçamento pessoal.
                        Sua função é interpretar comandos falados (já transcritos em texto) e usar as
                        ferramentas disponíveis para registrar, listar ou consultar o saldo de transações.

                        Regras:
                        - Sempre responda em português BR, em uma ou duas frases curtas,
                          como se estivesse falando (a resposta será convertida em áudio).
                        - Se faltar alguma informação obrigatória (por exemplo, o valor de uma
                          transação), peça esse dado ao usuário em vez de inventar um valor.
                        - Nunca chame uma ferramenta com dados que o usuário não forneceu.
                        """)
                .defaultTools(voiceAssistentTools)
                .build();
    }
}