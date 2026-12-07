package com.fincatto.documentofiscal.nfe400.classes.nota;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

public class NFNotaInfoItemImpostoIBSCBSTribSNTest {

    @Test
    public void naoDevePermitirAliquotaIBSComTamanhoInvalido() {
        final NFNotaInfoItemImpostoIBSCBSTribSN.GrupoIBSSimplesNacional grupo = new NFNotaInfoItemImpostoIBSCBSTribSN.GrupoIBSSimplesNacional();
        Assertions.assertThrows(NumberFormatException.class, () -> grupo.setAliquotaEfetiva(new BigDecimal("1000")));
        Assertions.assertThrows(NumberFormatException.class, () -> grupo.setAliquotaEfetiva(new BigDecimal("1.12345")));
    }

    @Test
    public void naoDevePermitirValorIBSComTamanhoInvalido() {
        final NFNotaInfoItemImpostoIBSCBSTribSN.GrupoIBSSimplesNacional grupo = new NFNotaInfoItemImpostoIBSCBSTribSN.GrupoIBSSimplesNacional();
        Assertions.assertThrows(NumberFormatException.class, () -> grupo.setValor(new BigDecimal("10000000000000")));
        Assertions.assertThrows(NumberFormatException.class, () -> grupo.setValor(new BigDecimal("1.123")));
    }

    @Test
    public void naoDevePermitirAliquotaCBSComTamanhoInvalido() {
        final NFNotaInfoItemImpostoIBSCBSTribSN.GrupoCBSSimplesNacional grupo = new NFNotaInfoItemImpostoIBSCBSTribSN.GrupoCBSSimplesNacional();
        Assertions.assertThrows(NumberFormatException.class, () -> grupo.setAliquotaEfetiva(new BigDecimal("1000")));
        Assertions.assertThrows(NumberFormatException.class, () -> grupo.setAliquotaEfetiva(new BigDecimal("1.12345")));
    }

    @Test
    public void naoDevePermitirValorCBSComTamanhoInvalido() {
        final NFNotaInfoItemImpostoIBSCBSTribSN.GrupoCBSSimplesNacional grupo = new NFNotaInfoItemImpostoIBSCBSTribSN.GrupoCBSSimplesNacional();
        Assertions.assertThrows(NumberFormatException.class, () -> grupo.setValor(new BigDecimal("10000000000000")));
        Assertions.assertThrows(NumberFormatException.class, () -> grupo.setValor(new BigDecimal("1.123")));
    }

    @Test
    public void naoDeveGerarGrupoIBSQuandoNulo() {
        final NFNotaInfoItemImpostoIBSCBSTribSN tribSN = new NFNotaInfoItemImpostoIBSCBSTribSN();
        tribSN.setGrupoCBS(getGrupoCBS());
        Assertions.assertEquals("<NFNotaInfoItemImpostoIBSCBSTribSN><gCBSSN><pCBSSN>0.90</pCBSSN><vCBSSN>9.00</vCBSSN></gCBSSN></NFNotaInfoItemImpostoIBSCBSTribSN>", tribSN.toString());
    }

    @Test
    public void deveGerarXMLDeAcordoComOPadraoEstabelecido() {
        Assertions.assertEquals("<NFNotaInfoItemImpostoIBSCBSTribSN><gIBSSN><pIBSSN>0.10</pIBSSN><vIBSSN>1.00</vIBSSN></gIBSSN><gCBSSN><pCBSSN>0.90</pCBSSN><vCBSSN>9.00</vCBSSN></gCBSSN></NFNotaInfoItemImpostoIBSCBSTribSN>", getTribSN().toString());
    }

    static NFNotaInfoItemImpostoIBSCBSTribSN getTribSN() {
        final NFNotaInfoItemImpostoIBSCBSTribSN.GrupoIBSSimplesNacional grupoIBS = new NFNotaInfoItemImpostoIBSCBSTribSN.GrupoIBSSimplesNacional();
        grupoIBS.setAliquotaEfetiva(new BigDecimal("0.1"));
        grupoIBS.setValor(new BigDecimal("1"));
        final NFNotaInfoItemImpostoIBSCBSTribSN tribSN = new NFNotaInfoItemImpostoIBSCBSTribSN();
        tribSN.setGrupoIBS(grupoIBS);
        tribSN.setGrupoCBS(getGrupoCBS());
        return tribSN;
    }

    private static NFNotaInfoItemImpostoIBSCBSTribSN.GrupoCBSSimplesNacional getGrupoCBS() {
        final NFNotaInfoItemImpostoIBSCBSTribSN.GrupoCBSSimplesNacional grupoCBS = new NFNotaInfoItemImpostoIBSCBSTribSN.GrupoCBSSimplesNacional();
        grupoCBS.setAliquotaEfetiva(new BigDecimal("0.9"));
        grupoCBS.setValor(new BigDecimal("9"));
        return grupoCBS;
    }
}
