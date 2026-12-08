package br.ufba.matc76.chamados.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import br.ufba.matc76.chamados.model.Chamado;
import br.ufba.matc76.chamados.model.Prioridade;
import br.ufba.matc76.chamados.model.Status;
import br.ufba.matc76.chamados.repository.ChamadoRepository;

@Configuration
public class DadosIniciais {
    @Bean
    CommandLineRunner seed(ChamadoRepository chamados) {
        return args -> {
            if (chamados.count() > 0) return; // não duplica a cada reinício
            chamados.save(new Chamado("Impressora não imprime", "Ana Souza", "Financeiro", Prioridade.MEDIA, Status.ABERTO));
            chamados.save(new Chamado("Computador não liga", "Bruno Lima", "RH", Prioridade.ALTA, Status.EM_ANDAMENTO));
            chamados.save(new Chamado("Sem acesso à rede Wi-Fi", "Carla Mendes", "Comercial", Prioridade.ALTA, Status.ABERTO));
            chamados.save(new Chamado("Reset de senha do e-mail", "Diego Rocha", "Financeiro", Prioridade.BAIXA, Status.RESOLVIDO));
            chamados.save(new Chamado("Impressora com papel atolado", "Elaine Costa", "Jurídico", Prioridade.BAIXA, Status.ABERTO));
            chamados.save(new Chamado("Servidor de arquivos lento", "Fábio Santos", "TI", Prioridade.ALTA, Status.RESOLVIDO));
            chamados.save(new Chamado("Instalação do pacote Office", "Gabriela Alves", "Marketing", Prioridade.MEDIA, Status.EM_ANDAMENTO));
            chamados.save(new Chamado("Conta de acesso bloqueada", "Henrique Dias", "RH", Prioridade.ALTA, Status.ABERTO));
            chamados.save(new Chamado("Monitor piscando", "Isabela Martins", "Comercial", Prioridade.MEDIA, Status.RESOLVIDO));
            chamados.save(new Chamado("Cabo de rede danificado", "João Pereira", "Financeiro", Prioridade.MEDIA, Status.EM_ANDAMENTO));
            chamados.save(new Chamado("Teclado com teclas falhando", "Karina Ribeiro", "Marketing", Prioridade.BAIXA, Status.EM_ANDAMENTO));
            chamados.save(new Chamado("VPN não conecta", "Lucas Ferreira", "TI", Prioridade.ALTA, Status.EM_ANDAMENTO));
        };
    }
}
