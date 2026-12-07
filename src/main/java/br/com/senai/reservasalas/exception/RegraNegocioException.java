package br.com.senai.reservasalas.exception;

/**
 * Lançada quando os dados estão no formato certo, mas violam uma regra de negócio:
 * <ul>
 *   <li>sala inativa;</li>
 *   <li>capacidade da sala excedida;</li>
 *   <li>período inválido (início não é anterior ao término).</li>
 * </ul>
 *
 * <p>Vira HTTP <b>422 Unprocessable Entity</b>: "entendi a requisição, o JSON está
 * correto, mas não consigo processar porque o conteúdo viola uma regra".
 * Isso diferencia do 400 (dado faltando/mal formatado).</p>
 *
 * <p>Obs.: responder 400 Bad Request para esses casos também é aceito por muitos
 * professores. O importante é ser coerente e saber justificar.</p>
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
