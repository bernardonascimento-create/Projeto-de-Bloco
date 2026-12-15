import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;


/*
 * CampusLab - TP1
 * Programa standalone que simula a validação de uma solicitação de empréstimo.

 * Regras verificadas (Documento de Requisitos):
 *   RN03 - somente usuário ativo pode solicitar
 *   RN04 - no máximo 2 empréstimos simultâneos (aguardando análise + ativos)
 *   RN05 - usuário com empréstimo em atraso não pode solicitar
 *   RN06 - somente equipamento Disponível pode ser solicitado
 *   RN08 - prazo de devolução de 7 dias corridos a partir da retirada
 */
public class Main {

    static final int LIMITE_EMPRESTIMOS = 2;
    static final int PRAZO_DIAS = 7;

    public static void main(String[] args) {
        Scanner entrada = new Scanner(System.in);

        System.out.println("=== CampusLab - Solicitação de empréstimo ===");

        System.out.print("Nome do solicitante: ");
        String nome = entrada.nextLine().trim();

        System.out.print("Matrícula: ");
        String matricula = entrada.nextLine().trim();

        boolean usuarioAtivo = lerSimNao(entrada, "O cadastro do usuário está ativo? (S/N): ");
        int emprestimosEmAndamento = lerInteiro(entrada,
                "Quantos empréstimos ele tem em andamento (aguardando análise + ativos)? ", 0, 10);
        boolean possuiAtraso = lerSimNao(entrada, "Ele possui algum empréstimo em atraso? (S/N): ");

        System.out.print("Código de patrimônio do equipamento: ");
        String patrimonio = entrada.nextLine().trim();

        System.out.println("Situação do equipamento:");
        System.out.println("  1 - Disponível");
        System.out.println("  2 - Reservado");
        System.out.println("  3 - Emprestado");
        System.out.println("  4 - Em manutenção");
        int situacaoEquipamento = lerInteiro(entrada, "Opção: ", 1, 4);

        // Verifica todas as regras e guarda os motivos de recusa (RNF03: mensagens claras)
        String motivos = "";
        int quantidadeMotivos = 0;

        if (!usuarioAtivo) {
            quantidadeMotivos++;
            motivos += "  - O cadastro do usuário está inativo (RN03).\n";
        }
        if (emprestimosEmAndamento >= LIMITE_EMPRESTIMOS) {
            quantidadeMotivos++;
            motivos += "  - O usuário já possui " + emprestimosEmAndamento
                    + " empréstimo(s) em andamento; o limite é " + LIMITE_EMPRESTIMOS + " (RN04).\n";
        }
        if (possuiAtraso) {
            quantidadeMotivos++;
            motivos += "  - O usuário possui empréstimo em atraso (RN05).\n";
        }
        if (situacaoEquipamento != 1) {
            quantidadeMotivos++;
            motivos += "  - O equipamento " + patrimonio + " está "
                    + nomeSituacao(situacaoEquipamento) + " e não pode ser solicitado (RN06).\n";
        }

        System.out.println();
        if (quantidadeMotivos == 0) {
            LocalDate retiradaHoje = LocalDate.now();
            LocalDate prazo = retiradaHoje.plusDays(PRAZO_DIAS);
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            System.out.println("SOLICITAÇÃO REGISTRADA");
            System.out.println("Solicitante: " + nome + " (matrícula " + matricula + ")");
            System.out.println("Equipamento: " + patrimonio);
            System.out.println("Situação da solicitação: Aguardando análise");
            System.out.println("Situação do equipamento: Reservado");
            System.out.println("Se a retirada for hoje (" + retiradaHoje.format(formato)
                    + "), a devolução deverá ocorrer até " + prazo.format(formato) + " (RN08).");
        } else {
            System.out.println("SOLICITAÇÃO RECUSADA - " + quantidadeMotivos + " motivo(s):");
            System.out.print(motivos);
        }

        entrada.close();
    }

    // Repete a pergunta até o usuário responder S ou N
    static boolean lerSimNao(Scanner entrada, String pergunta) {
        while (true) {
            System.out.print(pergunta);
            String resposta = entrada.nextLine().trim().toUpperCase();
            if (resposta.equals("S")) {
                return true;
            } else if (resposta.equals("N")) {
                return false;
            }
            System.out.println("Resposta inválida. Digite S para sim ou N para não.");
        }
    }

    // Repete a pergunta até o usuário digitar um número inteiro entre minimo e maximo
    static int lerInteiro(Scanner entrada, String pergunta, int minimo, int maximo) {
        while (true) {
            System.out.print(pergunta);
            String texto = entrada.nextLine().trim();
            try {
                int valor = Integer.parseInt(texto);
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
            } catch (NumberFormatException e) {
                // texto não é um número; cai na mensagem abaixo
            }
            System.out.println("Valor inválido. Digite um número de " + minimo + " a " + maximo + ".");
        }
    }

    static String nomeSituacao(int opcao) {
        if (opcao == 1) {
            return "Disponível";
        } else if (opcao == 2) {
            return "Reservado";
        } else if (opcao == 3) {
            return "Emprestado";
        } else {
            return "Em manutenção";
        }
    }
}
