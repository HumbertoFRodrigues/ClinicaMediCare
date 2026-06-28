package clinic.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.*;
import java.awt.*;

/**
 * Utilitários de validação e estilo para campos de formulário.
 *
 * Oferece:
 *  - DocumentFilters que bloqueiam caracteres inválidos em tempo real
 *  - Fábricas de campos pré-configurados (só dígitos, telefone, texto livre)
 *  - Métodos de feedback visual (borda vermelha para erro, borda normal para limpar)
 */
public final class Validadores {

    private Validadores() {}

    // ─── Filtros de documento ─────────────────────────────────────────────────

    /** Aceita apenas dígitos (0–9). Letras e símbolos são silenciosamente ignorados. */
    private static class FiltroDigitos extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int off, String s, AttributeSet a) throws BadLocationException {
            if (s != null) super.insertString(fb, off, s.replaceAll("[^0-9]", ""), a);
        }
        @Override
        public void replace(FilterBypass fb, int off, int len, String s, AttributeSet a) throws BadLocationException {
            if (s != null) super.replace(fb, off, len, s.replaceAll("[^0-9]", ""), a);
        }
    }

    /**
     * Aceita dígitos, +, -, (, ), ponto e espaço.
     * Ideal para números de telefone no formato moçambicano e internacional.
     */
    private static class FiltroTelefone extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int off, String s, AttributeSet a) throws BadLocationException {
            if (s != null) super.insertString(fb, off, s.replaceAll("[^0-9+\\-(). ]", ""), a);
        }
        @Override
        public void replace(FilterBypass fb, int off, int len, String s, AttributeSet a) throws BadLocationException {
            if (s != null) super.replace(fb, off, len, s.replaceAll("[^0-9+\\-(). ]", ""), a);
        }
    }

    // ─── Fábricas de campos ───────────────────────────────────────────────────

    /** Campo que aceita APENAS dígitos numéricos (0–9). Letras são bloqueadas. */
    public static JTextField campoDígitos(int colunas) {
        JTextField tf = new JTextField(colunas);
        estilizar(tf);
        ((AbstractDocument) tf.getDocument()).setDocumentFilter(new FiltroDigitos());
        return tf;
    }

    /** Campo para telefone: aceita dígitos, +, -, (, ), espaço. */
    public static JTextField campoTelefone(int colunas) {
        JTextField tf = new JTextField(colunas);
        estilizar(tf);
        ((AbstractDocument) tf.getDocument()).setDocumentFilter(new FiltroTelefone());
        return tf;
    }

    /** Campo de texto livre com estilo consistente. */
    public static JTextField campoTexto(int colunas) {
        JTextField tf = new JTextField(colunas);
        estilizar(tf);
        return tf;
    }

    // ─── Feedback visual ──────────────────────────────────────────────────────

    /** Aplica borda vermelha e fundo rosado — indica campo com erro. */
    public static void marcarErro(JTextField c) {
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xC62828), 2),
            new EmptyBorder(5, 8, 5, 8)));
        c.setBackground(new Color(0xFFF3F3));
    }

    /** Remove a marcação de erro, restaurando o estilo normal. */
    public static void limparErro(JTextField c) {
        estilizar(c);
        c.setBackground(Color.WHITE);
    }

    /** Limpa erros em vários campos de uma vez. */
    public static void limparErros(JTextField... campos) {
        for (JTextField c : campos) limparErro(c);
    }

    // ─── Estilo base dos campos ───────────────────────────────────────────────

    static void estilizar(JTextField tf) {
        tf.setFont(new Font("Arial", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xCCCCCC), 1),
            new EmptyBorder(5, 8, 5, 8)));
        tf.setBackground(Color.WHITE);
    }
}
