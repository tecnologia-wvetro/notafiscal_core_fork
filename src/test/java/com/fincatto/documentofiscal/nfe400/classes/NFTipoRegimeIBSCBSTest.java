package com.fincatto.documentofiscal.nfe400.classes;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class NFTipoRegimeIBSCBSTest {

    @Test
    public void deveRepresentarOCodigoCorretamente() {
        Assertions.assertEquals("1", NFTipoRegimeIBSCBS.SIMPLES_NACIONAL_REGIME_REGULAR.getCodigo());
        Assertions.assertEquals("2", NFTipoRegimeIBSCBS.NORMAL_OPCAO_PENDENTE_SIMPLES_NACIONAL.getCodigo());
        Assertions.assertEquals("3", NFTipoRegimeIBSCBS.NORMAL_OPCAO_PENDENTE_SIMPLES_NACIONAL_EXCESSO_SUBLIMITE.getCodigo());
        Assertions.assertEquals("4", NFTipoRegimeIBSCBS.NORMAL_OPCAO_PENDENTE_SIMPLES_NACIONAL_REGIME_REGULAR.getCodigo());
    }

    @Test
    public void deveObterPeloCodigoCorretamente() {
        for (final NFTipoRegimeIBSCBS tipo : NFTipoRegimeIBSCBS.values()) {
            Assertions.assertEquals(tipo, NFTipoRegimeIBSCBS.valueOfCodigo(tipo.getCodigo()));
        }
    }

    @Test
    public void deveObterNuloCasoNaoExistaCodigo() {
        Assertions.assertNull(NFTipoRegimeIBSCBS.valueOfCodigo("5"));
    }

    @Test
    public void deveRetornarStringficadoCorretamente() {
        Assertions.assertEquals("1 - Contribuinte do Simples Nacional (CRT=1 ou 2) com opção pelo regime regular do IBS e da CBS", NFTipoRegimeIBSCBS.SIMPLES_NACIONAL_REGIME_REGULAR.toString());
    }
}
