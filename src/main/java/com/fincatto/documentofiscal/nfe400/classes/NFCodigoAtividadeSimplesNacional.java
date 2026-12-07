package com.fincatto.documentofiscal.nfe400.classes;

/**
 * cAtivSN - Código de atividade do Simples Nacional.<br>
 * Informar somente quando o emitente for optante do Simples Nacional ou estiver com opção pendente.
 */
public enum NFCodigoAtividadeSimplesNacional {

    REVENDA_MERCADORIAS_ANEXO_I("01", "Revenda de mercadorias, venda de mercadorias industrializadas pelo contribuinte - Anexo I"),
    DEMAIS_BENS_MATERIAIS_SEM_ICMS_ANEXO_I("02", "Opera\u00e7\u00f5es com os demais bens materiais, sem incid\u00eancia de ICMS - Anexo I"),
    INDUSTRIALIZACAO_INCENTIVADA_ZFM_ANEXO_II("03", "Venda de mercadorias industrializadas pelo contribuinte, com industrializa\u00e7\u00e3o incentivada na Zona Franca de Manaus - Anexo II"),
    DEMAIS_BENS_MATERIAIS_ZFM_SEM_ICMS_ANEXO_II("04", "Opera\u00e7\u00f5es com os demais bens materiais, com industrializa\u00e7\u00e3o incentivada na Zona Franca de Manaus, sem incid\u00eancia de ICMS - Anexo II"),
    OPERACOES_NAO_TRIBUTAVEIS("90", "Opera\u00e7\u00f5es n\u00e3o Tribut\u00e1veis");

    private final String codigo;
    private final String descricao;

    NFCodigoAtividadeSimplesNacional(final String codigo, final String descricao) {
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public String getCodigo() {
        return this.codigo;
    }

    public String getDescricao() {
        return this.descricao;
    }

    public static NFCodigoAtividadeSimplesNacional valueOfCodigo(final String codigo) {
        for (final NFCodigoAtividadeSimplesNacional atividade : NFCodigoAtividadeSimplesNacional.values()) {
            if (atividade.getCodigo().equals(codigo)) {
                return atividade;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return codigo + " - " + descricao;
    }
}
