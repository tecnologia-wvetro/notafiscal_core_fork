package com.fincatto.documentofiscal.nfe400.classes.nota;

import com.fincatto.documentofiscal.nfe400.FabricaDeObjetosFake;
import com.fincatto.documentofiscal.nfe400.classes.NFCodigoAtividadeSimplesNacional;
import com.fincatto.documentofiscal.nfe400.classes.NFNotaInfoImpostoTributacaoIBSCBS;
import com.fincatto.documentofiscal.nfe400.classes.NFTipoRegimeIBSCBS;
import com.fincatto.documentofiscal.validadores.DFXMLValidador;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.xml.sax.SAXParseException;

import java.math.BigDecimal;

/**
 * Campos do PL_010h (tpRegimeIBSCBS, cAtivSN e gTribSN) validados contra o leiauteNFe_v4.00.xsd.
 */
public class NFNotaSimplesNacionalIBSCBSXSDTest {

    @Test
    public void deveGerarGrupoTributacaoSimplesNacionalNaOrdemDoXSD() {
        final NFNotaInfoItemImpostoIBSCBS ibsCbs = getIbsCbs();
        final NFNotaInfoIBSCBSGrupoEstornoCredito estorno = new NFNotaInfoIBSCBSGrupoEstornoCredito();
        estorno.setValorIbsEstornado(new BigDecimal("1"));
        estorno.setValorCbsEstornado(new BigDecimal("2"));
        ibsCbs.setGrupoEstornoCredito(estorno);

        Assertions.assertEquals("<NFNotaInfoItemImpostoIBSCBS><CST>000</CST><cClassTrib>000001</cClassTrib>"
                + "<gTribSN><gIBSSN><pIBSSN>0.10</pIBSSN><vIBSSN>1.00</vIBSSN></gIBSSN><gCBSSN><pCBSSN>0.90</pCBSSN><vCBSSN>9.00</vCBSSN></gCBSSN></gTribSN>"
                + "<gEstornoCred><vIBSEstCred>1.00</vIBSEstCred><vCBSEstCred>2.00</vCBSEstCred></gEstornoCred></NFNotaInfoItemImpostoIBSCBS>", ibsCbs.toString());
    }

    @Test
    public void naoDeveGerarGrupoTributacaoSimplesNacionalQuandoNulo() {
        final NFNotaInfoItemImpostoIBSCBS ibsCbs = getIbsCbs();
        ibsCbs.setGrupoTributacaoSimplesNacional(null);
        Assertions.assertFalse(ibsCbs.toString().contains("gTribSN"));
    }

    /**
     * Sem certificado, o unico erro esperado e a ausencia da Signature.
     */
    @Test
    public void deveValidarCamposNovosContraXSD() throws Exception {
        final NFNota nota = FabricaDeObjetosFake.getNFNota();
        final NFNotaInfo info = nota.getInfo();
        info.getEmitente().setTipoRegimeIBSCBS(NFTipoRegimeIBSCBS.SIMPLES_NACIONAL_REGIME_REGULAR);

        final NFNotaInfoItem item = info.getItens().get(0);
        item.getProduto().setCodigoAtividadeSimplesNacional(NFCodigoAtividadeSimplesNacional.REVENDA_MERCADORIAS_ANEXO_I);
        item.getImposto().setIbsCbs(getIbsCbs());

        final NFNotaInfoIBSCBSTot.GTribSN totalSimplesNacional = new NFNotaInfoIBSCBSTot.GTribSN();
        totalSimplesNacional.setVIBSSN(new BigDecimal("1"));
        totalSimplesNacional.setVCBSSN(new BigDecimal("9"));
        final NFNotaInfoIBSCBSTot ibsCbsTot = new NFNotaInfoIBSCBSTot();
        ibsCbsTot.setVBCIBSCBS(new BigDecimal("100"));
        ibsCbsTot.setGrupoTributacaoSimplesNacional(totalSimplesNacional);
        info.getTotal().setIbscbsTot(ibsCbsTot);

        final String xml = nota.toString();
        Assertions.assertTrue(xml.contains("<CRT>3</CRT><tpRegimeIBSCBS>1</tpRegimeIBSCBS>"), xml);
        Assertions.assertTrue(xml.contains("<cAtivSN>01</cAtivSN>"), xml);
        Assertions.assertTrue(xml.contains("<IBSCBSTot><vBCIBSCBS>100.00</vBCIBSCBS><gTribSN><vIBSSN>1.00</vIBSSN><vCBSSN>9.00</vCBSSN></gTribSN></IBSCBSTot>"), xml);
        try {
            DFXMLValidador.validaNota400(xml);
            Assertions.fail("Esperava falha de validacao apenas pela ausencia da assinatura (Signature)");
        } catch (final SAXParseException e) {
            Assertions.assertTrue(e.getMessage().contains("Signature"), e.getMessage());
        }
    }

    private static NFNotaInfoItemImpostoIBSCBS getIbsCbs() {
        final NFNotaInfoItemImpostoIBSCBS ibsCbs = new NFNotaInfoItemImpostoIBSCBS();
        ibsCbs.setCst(NFNotaInfoImpostoTributacaoIBSCBS.CST_000);
        ibsCbs.setcClassTrib("000001");
        ibsCbs.setGrupoTributacaoSimplesNacional(NFNotaInfoItemImpostoIBSCBSTribSNTest.getTribSN());
        return ibsCbs;
    }
}
