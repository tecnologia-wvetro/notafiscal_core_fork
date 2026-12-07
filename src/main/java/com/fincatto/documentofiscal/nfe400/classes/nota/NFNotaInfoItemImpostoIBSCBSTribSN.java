package com.fincatto.documentofiscal.nfe400.classes.nota;

import com.fincatto.documentofiscal.DFBase;
import com.fincatto.documentofiscal.validadores.DFBigDecimalValidador;
import org.simpleframework.xml.Element;

import java.math.BigDecimal;

/**
 * gTribSN - Grupo de informações da composição do valor do IBS e da CBS para o Simples Nacional (tipo TTribSN).
 */
public class NFNotaInfoItemImpostoIBSCBSTribSN extends DFBase {

    private static final long serialVersionUID = 4517326602468201557L;

    @Element(name = "gIBSSN", required = false)
    private GrupoIBSSimplesNacional grupoIBS;

    @Element(name = "gCBSSN")
    private GrupoCBSSimplesNacional grupoCBS;

    public GrupoIBSSimplesNacional getGrupoIBS() {
        return this.grupoIBS;
    }

    public void setGrupoIBS(final GrupoIBSSimplesNacional grupoIBS) {
        this.grupoIBS = grupoIBS;
    }

    public GrupoCBSSimplesNacional getGrupoCBS() {
        return this.grupoCBS;
    }

    public void setGrupoCBS(final GrupoCBSSimplesNacional grupoCBS) {
        this.grupoCBS = grupoCBS;
    }

    /**
     * gIBSSN - Grupo de informações da composição do valor do IBS para o Simples Nacional.
     */
    public static class GrupoIBSSimplesNacional extends DFBase {

        private static final long serialVersionUID = -3061873245806574012L;

        @Element(name = "pIBSSN")
        private String aliquotaEfetiva;

        @Element(name = "vIBSSN")
        private String valor;

        public String getAliquotaEfetiva() {
            return this.aliquotaEfetiva;
        }

        public void setAliquotaEfetiva(final BigDecimal aliquotaEfetiva) {
            this.aliquotaEfetiva = DFBigDecimalValidador.tamanho7ComAte4CasasDecimais(aliquotaEfetiva, "Alíquota efetiva do IBS para os Optantes do Simples");
        }

        public String getValor() {
            return this.valor;
        }

        public void setValor(final BigDecimal valor) {
            this.valor = DFBigDecimalValidador.tamanho13Com2CasasDecimais(valor, "Valor do IBS para os Optantes do Simples Nacional");
        }
    }

    /**
     * gCBSSN - Grupo de informações da composição do valor da CBS para o Simples Nacional.
     */
    public static class GrupoCBSSimplesNacional extends DFBase {

        private static final long serialVersionUID = 8745183170952330186L;

        @Element(name = "pCBSSN")
        private String aliquotaEfetiva;

        @Element(name = "vCBSSN")
        private String valor;

        public String getAliquotaEfetiva() {
            return this.aliquotaEfetiva;
        }

        public void setAliquotaEfetiva(final BigDecimal aliquotaEfetiva) {
            this.aliquotaEfetiva = DFBigDecimalValidador.tamanho7ComAte4CasasDecimais(aliquotaEfetiva, "Alíquota efetiva da CBS para os Optantes do Simples");
        }

        public String getValor() {
            return this.valor;
        }

        public void setValor(final BigDecimal valor) {
            this.valor = DFBigDecimalValidador.tamanho13Com2CasasDecimais(valor, "Valor da CBS para os Optantes do Simples Nacional");
        }
    }
}
