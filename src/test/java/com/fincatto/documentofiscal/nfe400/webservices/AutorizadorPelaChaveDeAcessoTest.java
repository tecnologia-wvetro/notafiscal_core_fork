package com.fincatto.documentofiscal.nfe400.webservices;

import com.fincatto.documentofiscal.DFAmbiente;
import com.fincatto.documentofiscal.DFUnidadeFederativa;
import com.fincatto.documentofiscal.nfe.NFTipoEmissao;
import com.fincatto.documentofiscal.nfe.NFeConfig;
import com.fincatto.documentofiscal.nfe400.NFeConfigFake;
import com.fincatto.documentofiscal.nfe400.classes.NFAutorizador400;
import com.fincatto.documentofiscal.utils.DFHttpClient;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;

/**
 * Confere o endereco escolhido pela chave de acesso nos servicos que usam
 * {@link NFAutorizador400#valueOfChaveAcesso(String)}, com CNPJ numerico e alfanumerico.
 * O envio e interrompido antes da rede. CNPJs ficticios.
 */
public class AutorizadorPelaChaveDeAcessoTest {

    private static final String CNPJ_NUMERICO = "12345678000195";
    private static final String CNPJ_COM_3_LETRAS = "12ABC345000188";
    private static final String CNPJ_COM_4_LETRAS = "12ABC34500D134";
    private static final String EVENTO_ASSINADO = "<envEvento/>";

    @ParameterizedTest
    @ValueSource(strings = {CNPJ_NUMERICO, CNPJ_COM_3_LETRAS, CNPJ_COM_4_LETRAS})
    public void deveEscolherAutorizadorPorUFETipoDeEmissao(final String cnpj) {
        for (final NFAutorizador400 autorizador : NFAutorizador400.values()) {
            for (final DFUnidadeFederativa uf : autorizador.getUFs()) {
                for (final NFTipoEmissao tipoEmissao : NFTipoEmissao.values()) {
                    final String chave = chave(uf, cnpj, "55", tipoEmissao);
                    Assertions.assertEquals(autorizadorEsperado(uf, tipoEmissao), NFAutorizador400.valueOfChaveAcesso(chave), chave);
                }
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {CNPJ_NUMERICO, CNPJ_COM_3_LETRAS, CNPJ_COM_4_LETRAS})
    public void deveConsultarNotaNoEnderecoDoAutorizador(final String cnpj) {
        final String nfe = chave(DFUnidadeFederativa.SP, cnpj, "55", NFTipoEmissao.EMISSAO_NORMAL);
        final String nfce = chave(DFUnidadeFederativa.SP, cnpj, "65", NFTipoEmissao.EMISSAO_NORMAL);
        final String svcan = chave(DFUnidadeFederativa.SP, cnpj, "55", NFTipoEmissao.CONTINGENCIA_SVCAN);
        final String svcrs = chave(DFUnidadeFederativa.PR, cnpj, "55", NFTipoEmissao.CONTINGENCIA_SVCRS);
        assertEndereco("https://homologacao.nfe.fazenda.sp.gov.br/ws/nfeconsultaprotocolo4.asmx", http -> new WSNotaConsulta(config(), http).consultaNotaAsString(nfe));
        assertEndereco("https://homologacao.nfce.fazenda.sp.gov.br/ws/NFeConsultaProtocolo4.asmx", http -> new WSNotaConsulta(config(), http).consultaNotaAsString(nfce));
        assertEndereco(NFAutorizador400.SVAN.getNfeConsultaProtocolo(DFAmbiente.HOMOLOGACAO), http -> new WSNotaConsulta(config(), http).consultaNotaAsString(svcan));
        assertEndereco(NFAutorizador400.SVRS.getNfeConsultaProtocolo(DFAmbiente.HOMOLOGACAO), http -> new WSNotaConsulta(config(), http).consultaNotaAsString(svcrs));
    }

    @ParameterizedTest
    @ValueSource(strings = {CNPJ_NUMERICO, CNPJ_COM_3_LETRAS, CNPJ_COM_4_LETRAS})
    public void deveCancelarNotaNoEnderecoDoAutorizador(final String cnpj) {
        final String normal = chave(DFUnidadeFederativa.SP, cnpj, "55", NFTipoEmissao.EMISSAO_NORMAL);
        final String svcan = chave(DFUnidadeFederativa.SP, cnpj, "55", NFTipoEmissao.CONTINGENCIA_SVCAN);
        assertEndereco(NFAutorizador400.SP.getRecepcaoEvento(DFAmbiente.HOMOLOGACAO), http -> new WSCancelamento(config(), http).cancelaNotaAssinada(normal, EVENTO_ASSINADO));
        assertEndereco(NFAutorizador400.SVAN.getRecepcaoEvento(DFAmbiente.HOMOLOGACAO), http -> new WSCancelamento(config(), http).cancelaNotaAssinada(svcan, EVENTO_ASSINADO));
    }

    @ParameterizedTest
    @ValueSource(strings = {CNPJ_NUMERICO, CNPJ_COM_3_LETRAS, CNPJ_COM_4_LETRAS})
    public void deveCorrigirNotaNoEnderecoDoAutorizador(final String cnpj) {
        final String normal = chave(DFUnidadeFederativa.PR, cnpj, "55", NFTipoEmissao.EMISSAO_NORMAL);
        final String svcrs = chave(DFUnidadeFederativa.PR, cnpj, "55", NFTipoEmissao.CONTINGENCIA_SVCRS);
        assertEndereco(NFAutorizador400.PR.getRecepcaoEvento(DFAmbiente.HOMOLOGACAO), http -> new WSCartaCorrecao(config(), http).corrigeNotaAssinada(normal, EVENTO_ASSINADO));
        assertEndereco(NFAutorizador400.SVRS.getRecepcaoEvento(DFAmbiente.HOMOLOGACAO), http -> new WSCartaCorrecao(config(), http).corrigeNotaAssinada(svcrs, EVENTO_ASSINADO));
    }

    @ParameterizedTest
    @ValueSource(strings = {CNPJ_NUMERICO, CNPJ_COM_3_LETRAS, CNPJ_COM_4_LETRAS})
    public void deveManifestarDestinatarioNoAmbienteNacional(final String cnpj) {
        final String chave = chave(DFUnidadeFederativa.SP, cnpj, "55", NFTipoEmissao.EMISSAO_NORMAL);
        assertEndereco(NFAutorizador400.AN.getRecepcaoEventoAN(DFAmbiente.HOMOLOGACAO), http -> new WSManifestacaoDestinatario(config(), http).manifestaDestinatarioNotaAssinada(chave, EVENTO_ASSINADO));
    }

    @ParameterizedTest
    @ValueSource(strings = {CNPJ_NUMERICO, CNPJ_COM_3_LETRAS, CNPJ_COM_4_LETRAS})
    public void deveBaixarXMLDaNFCeNoEnderecoDeSP(final String cnpj) {
        final String chave = chave(DFUnidadeFederativa.SP, cnpj, "65", NFTipoEmissao.EMISSAO_NORMAL);
        assertEndereco("https://homologacao.nfce.fazenda.sp.gov.br/ws/NFCeDownloadXML.asmx", http -> new WSNFCeDownloadXML(config(), http).downloadXML(chave));
    }

    private static NFAutorizador400 autorizadorEsperado(final DFUnidadeFederativa uf, final NFTipoEmissao tipoEmissao) {
        switch (tipoEmissao) {
            case CONTINGENCIA_SVCAN:
                return NFAutorizador400.SVAN;
            case CONTINGENCIA_SVCRS:
                return NFAutorizador400.SVRS;
            default:
                return NFAutorizador400.valueOfCodigoUF(uf);
        }
    }

    private static String chave(final DFUnidadeFederativa uf, final String cnpj, final String modelo, final NFTipoEmissao tipoEmissao) {
        final String semDV = uf.getCodigoIbge() + "2612" + cnpj + modelo + "001" + "000000123" + tipoEmissao.getCodigo() + "12345678";
        int soma = 0;
        for (int i = 0; i < semDV.length(); i++) {
            soma += (semDV.charAt(semDV.length() - 1 - i) - '0') * (2 + i % 8);
        }
        final int resto = soma % 11;
        return semDV + (resto < 2 ? 0 : 11 - resto);
    }

    private static NFeConfig config() {
        return new NFeConfigFake();
    }

    private static void assertEndereco(final String esperado, final Envio envio) {
        final Executable execucao = () -> {
            try (DFHttpClient http = new HttpInterrompido()) {
                envio.enviar(http);
            }
        };
        Assertions.assertEquals(esperado, Assertions.assertThrows(EnvioInterrompido.class, execucao).getMessage());
    }

    private interface Envio {
        void enviar(DFHttpClient http) throws Exception;
    }

    private static class EnvioInterrompido extends IOException {
        private static final long serialVersionUID = 1L;

        EnvioInterrompido(final String endpoint) {
            super(endpoint);
        }
    }

    private static class HttpInterrompido extends DFHttpClient {
        HttpInterrompido() throws NoSuchAlgorithmException {
            super(SSLContext.getDefault(), config());
        }

        @Override
        public String postSoap(final String endpoint, final String soapAction, final String envelopeXml) throws IOException {
            throw new EnvioInterrompido(endpoint);
        }
    }
}
