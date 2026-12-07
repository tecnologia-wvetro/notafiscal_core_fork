package com.fincatto.documentofiscal.nfe400.classes;

/**
 * C21a - tpRegimeIBSCBS - Tipo de Regime de Apuração do IBS e da CBS.
 */
public enum NFTipoRegimeIBSCBS {

    SIMPLES_NACIONAL_REGIME_REGULAR("1", "Contribuinte do Simples Nacional (CRT=1 ou 2) com op\u00e7\u00e3o pelo regime regular do IBS e da CBS"),
    NORMAL_OPCAO_PENDENTE_SIMPLES_NACIONAL("2", "Contribuinte do Regime Normal (CRT=3) com op\u00e7\u00e3o pendente pelo CRT=1-Simples Nacional sem regime regular do IBS e da CBS"),
    NORMAL_OPCAO_PENDENTE_SIMPLES_NACIONAL_EXCESSO_SUBLIMITE("3", "Contribuinte do Regime Normal (CRT=3) com op\u00e7\u00e3o pendente pelo CRT=2-Simples Nacional, excesso sublimite de receita bruta sem regime regular do IBS e da CBS"),
    NORMAL_OPCAO_PENDENTE_SIMPLES_NACIONAL_REGIME_REGULAR("4", "Contribuinte do Regime Normal (CRT=3) com op\u00e7\u00e3o pendente pelo Simples Nacional (CRT=1 ou 2), com regime regular do IBS e da CBS");

    private final String codigo;
    private final String descricao;

    NFTipoRegimeIBSCBS(final String codigo, final String descricao) {
        this.codigo = codigo;
        this.descricao = descricao;
    }

    public String getCodigo() {
        return this.codigo;
    }

    public String getDescricao() {
        return this.descricao;
    }

    public static NFTipoRegimeIBSCBS valueOfCodigo(final String codigo) {
        for (final NFTipoRegimeIBSCBS tipo : NFTipoRegimeIBSCBS.values()) {
            if (tipo.getCodigo().equals(codigo)) {
                return tipo;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return codigo + " - " + descricao;
    }
}
