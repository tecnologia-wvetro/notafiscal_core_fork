# DAMDFE rodoviário em retrato: plano de implementação

> **Para agentes:** SUB-SKILL OBRIGATÓRIA: use superpowers:subagent-driven-development ou superpowers:executing-plans para executar este plano tarefa a tarefa. Os passos usam caixas (`- [ ]`).

**Objetivo:** gerar em PDF o DAMDFE (MDF-e modelo 58, modal rodoviário, A4 retrato, emissão normal) a partir do XML autorizado (`mdfeProc`), sem acessar a SEFAZ.

**Arquitetura:** novo pacote `mdfe3/damdfe`, com um gerador público e classes internas por bloco, como o DANFE já faz. O desenho reaproveita `DanfeCanvas` e `DanfeFormatador`, que passam a ser públicos no mesmo pacote.

**Tecnologias:** Java 11, PDFBox e ZXing (já no `pom.xml`), JUnit 5.

**Especificação:** MOC MDF-e, Anexo II (DAMDFE), versão 3.00B, capa de agosto/2021, publicado em 07/12/2022 em https://dfe-portal.svrs.rs.gov.br/Mdfe/Documentos (`MOC_MDFe_Anexo II - DAMDFE_v3.00b.docx`). Os números de seção abaixo são desse manual. O modelo de dados vem do XSD `PL_MDFe_300b_NT012025_1.03`.

## Leiaute (seção 2.7.1, emissão normal)

De cima para baixo:

| Bloco | Conteúdo | Origem no XML |
|---|---|---|
| Emitente | Logotipo, razão social, endereço, município-UF, CEP, CNPJ, IE, RNTRC | `emit`, `infANTT/RNTRC` |
| QR Code | À direita, no topo | `infMDFeSupl/qrCodMDFe` |
| Título | "DAMDFE - Documento Auxiliar de Manifesto Eletrônico de Documentos Fiscais" | fixo |
| Identificação | Modelo, Série, Número, FL (n/N), Data e hora de Emissão, UF Carreg., UF Descarreg. | `mod`, `serie`, `nMDF`, `dhEmi`, `UFIni`, `UFFim` |
| "Modelo Rodoviário de Carga" | Qtd. CTe, Qtd. NFe, Peso total (Kg) | `qCTe`, `qNFe`, `qCarga`, `cUnid` |
| "CONTROLE DO FISCO" | Código de barras, Chave de Acesso, "Consulte em" e endereço | `Id` |
| Protocolo de autorização | Número, data e hora | `nProt`, `dhRecbto` |
| Veículo | Placa, RNTRC | `veicTracao`, `veicReboque` |
| Condutor | CPF, Nome | `condutor` |
| Vale Pedágio | Responsável CNPJ, Fornecedor CNPJ, N° Comprovante | `disp`: `CNPJPg` ou `CPFPg`, `CNPJForn`, `nCompra` |
| Observações | Texto livre | `infAdFisco`, `infCpl` |

**Regras com valor exato**
- Código de barras (2.2): CODE-128C, chave de 44 posições, área de 3 x 9 cm, altura da barra entre 1,5 e 2,5 cm, módulo de no máximo 0,03 cm, margem clara de 10 módulos de cada lado, resolução mínima de 300 dpi.
- QR Code (2.3 e 2.6.2): mínimo de 25 x 25 mm, com 22 mm de conteúdo e 3 mm de margem.
- Homologação (2.5): na área do protocolo, centralizado e em caixa alta: "EMITIDO EM AMBIENTE DE HOMOLOGAÇÃO – SEM VALOR FISCAL".
- Papel comum, retrato ou paisagem (2.6.1). Quantas folhas forem necessárias (2.1).
- Só informações do XML, exceto o protocolo (2.1). Campos extras só abaixo do leiaute padrão (2.1).

**Visual aprovado em 22/12/2026** pelo solicitante, a partir de um protótipo com dados fictícios. A aprovação é do visual; a validação fiscal continua pendente. Medidas do protótipo, em pontos, a partir da margem de 8 mm do `DanfeCanvas`:
- Duas colunas: esquerda com 250 de largura; direita a partir de 270 até a borda.
- Topo de cada bloco: emitente 0, título 58, identificação 76, "Modelo Rodoviário de Carga" 122, quantidades e barras 142, protocolo e chave 191, veículo e condutor 252. Vale-pedágio e observações vêm em seguida, conforme o número de linhas.
- Quadros com fundo RGB 235, 235, 235, altura 29, rótulo em corpo 7 e valor em negrito 9,5. Títulos de bloco em negrito 12.
- Barras com 15 mm de altura (reduzidas de 20 mm a pedido do solicitante) e módulo de 90 mm / 297. QR Code com 22 mm, a 1,5 mm do topo e da direita.
- Fonte Helvetica.

**O que o modelo normal não traz**
- Relação de documentos fiscais: só aparece no modelo de contingência, onde é obrigatória (2.4).
- CIOT, seguro, percurso, municípios, lacres e quantidade de MDF-e.

## Decisões e pontos para validação fiscal

| Ponto | Proposta | Situação |
|---|---|---|
| Endereço de consulta | Usar `https://dfe-portal.svrs.rs.gov.br/MDFe/consulta`, que já está em `MDFGeraQRCode`. O manual mostra `dfe-portal.sefazvirtual.rs.gov.br` | Validar |
| Veículo sem `prop` | Imprimir o RNTRC do emitente | Hipótese; validar |
| Peso em tonelada (`cUnid` 02) | Rótulo "Peso total (Ton)", sem converter | Validar |
| Rodapé "Emitido por..." | Não oferecer, pela regra de só imprimir dados do XML | Validar |
| Cor de fundo dos quadros | Cinza claro; o manual mostra azul e cinza, sem exigir no texto | Validar |
| Repetir o topo nas folhas seguintes | Sim; o manual não define | Hipótese |
| Chave alfanumérica (NT 2026.004) | O CODE-128C só codifica números; deixar o ZXing alternar o subconjunto | Validar |
| Vale-pedágio sem responsável no XML | Imprimir o CNPJ ou CPF do emitente: o XSD só pede o campo quando o responsável é outro | Validar |
| Fuso horário no protocolo | Não imprimir; o modelo mostra "-03:00", mas o texto não exige | Validar |
| Notas Técnicas do MDF-e de 2023 a 2026 | Conferidas em 22/12/2026: 2023.001, 2023.002, 2024.001, 2024.002, 2025.001 e 2026.001 não alteram o DAMDFE | Concluído |

O portal também lista schemas `NT012025_1.04`, e o repositório usa o 1.03. Isso é assunto separado deste plano.

**Fora desta versão:** outros modais, paisagem, contingência, cancelado, encerrado e método no `WSFacade` (exige certificado, e o PDF não precisa). O manual não traz modelo de cancelado nem de encerrado.

## Restrições globais

- `<release>11</release>`: sem `record`, `switch` com `->`, text blocks ou `List.toList()`.
- Mensagens, comentários, commits e identificadores em português.
- Não alterar a versão do `pom.xml` nem incluir em commit a alteração local que já existe nele.
- Nenhuma dependência nova.
- Testes só com dados fictícios, sem SEFAZ nem certificado real.
- Os PDFs de NF-e e NFC-e não podem mudar.
- Branch própria a partir da `master`: `feat/damdfe-rodoviario`.

## Pontos de atenção na revisão

1. Muitas linhas de vale-pedágio: continua em novas folhas, sem perder nem repetir comprovantes (Tarefa 3).
2. XML de outro modal: mensagem que cita o modal, não "XML inválido" (Tarefa 1).
3. XML sem `infMDFeSupl`, que é opcional no XSD: PDF sem QR Code, sem erro (Tarefa 2).
4. Emitente com CPF, ou CNPJ alfanumérico: impresso corretamente (Tarefa 2).
5. Grupos opcionais ausentes (`infANTT`, reboque, `prop`, `infAdic`): sem `NullPointerException` (Tarefa 3).

## Arquivos

| Arquivo | Ação | Responsabilidade |
|---|---|---|
| `src/main/java/com/fincatto/documentofiscal/nfe400/danfe/DanfeCanvas.java` | Modificar | Visibilidade pública e fundo de quadro |
| `src/main/java/com/fincatto/documentofiscal/nfe400/danfe/DanfeFormatador.java` | Modificar | Visibilidade pública |
| `src/main/java/com/fincatto/documentofiscal/mdfe3/damdfe/MDFGeraDamdfe.java` | Criar | Leitura, validação e montagem |
| `src/main/java/com/fincatto/documentofiscal/mdfe3/damdfe/DamdfeCabecalho.java` | Criar | Do emitente ao protocolo |
| `src/main/java/com/fincatto/documentofiscal/mdfe3/damdfe/DamdfeRodoviario.java` | Criar | Veículo, condutor, vale-pedágio e observações |
| `src/test/java/com/fincatto/documentofiscal/mdfe3/damdfe/*Test.java` | Criar | Uma classe de teste por classe |
| `README.md` | Modificar | Seção "Gerar o DAMDFE em PDF" |

---

### Tarefa 0: Fechar o leiaute

- [x] **Passo 1:** obter e ler o Anexo II 3.00B.
- [x] **Passo 2:** conferir as Notas Técnicas do MDF-e de 2023 a 2026.
- [ ] **Passo 3:** responsável fiscal da W.Vetro valida a tabela "Decisões e pontos para validação fiscal".

### Tarefa 1: Gerador, validação e acesso ao desenho

**Interfaces**
- Produz: `public class MDFGeraDamdfe` com `public byte[] gerar(String xmlMdfe, byte[] logoImage)` e `public byte[] gerar(MDFProcessado mdfe, byte[] logoImage)`. Logotipo nulo ou inválido deixa o espaço em branco.
- Produz: `DanfeCanvas`, seu construtor `(PDDocument)`, `Alinhamento` e os métodos de desenho usados aqui como `public`; idem para `DanfeFormatador`. O Javadoc informa que são de uso interno.
- Produz: `public void fundo(float x, float largura, float altura, Color cor)` em `DanfeCanvas`, que pinta um retângulo a partir do cursor sem movê-lo.

- [ ] **Passo 1:** criar a branch a partir da `master`, preservando a alteração local do `pom.xml`.
- [ ] **Passo 2:** escrever `MDFGeraDamdfeTest` com `FabricaDeObjetosFakeMDFe.getMDFProcessado()`:

| Teste | Entrada | Resultado esperado |
|---|---|---|
| `deveGerarPdfEmA4Retrato` | nota fake | página de `PDRectangle.A4` |
| `deveGerarOMesmoTextoPeloXmlEPeloObjeto` | `toString()` e objeto | textos extraídos iguais |
| `deveRecusarXmlNuloOuVazio` | `null`, `" "` | `"XML do MDF-e não informado"` |
| `deveRecusarXmlInvalido` | `"<a/>"` | `"XML do MDF-e inválido"` |
| `deveRecusarOutroModal` | `<modal>2</modal>` com `<aereo/>` no lugar de `<rodo>` | `"DAMDFE disponível só para o modal rodoviário"` |
| `deveRecusarContingenciaSemProtocolo` | `tpEmis` 2, protocolo nulo | `"DAMDFE em contingência não é suportado"` |
| `deveRecusarSemProtocolo` | `tpEmis` 1, protocolo nulo | `"MDF-e sem protocolo de autorização: não é possível gerar o DAMDFE"` |
| `deveRecusarNaoAutorizado` | `cStat` 204 | `"MDF-e não autorizado (cStat diferente de 100): não é possível gerar o DAMDFE"` |

Todas as recusas são `IllegalArgumentException`. O MDF-e emitido em contingência e já autorizado é aceito.

- [ ] **Passo 3:** rodar `mvn test -Dtest=MDFGeraDamdfeTest`. Esperado: falha de compilação.
- [ ] **Passo 4:** abrir a visibilidade e criar `fundo`, sem mudar nenhum método existente.
- [ ] **Passo 5:** implementar `MDFGeraDamdfe`. Ler com `new DFPersister(false)`: a leitura estrita falha em outro modal e em `infNFePrestParcial`, que o modelo não mapeia. Ordem de validação: modal, contingência, protocolo, `cStat`.
- [ ] **Passo 6:** rodar `mvn test -Dtest='MDFGeraDamdfeTest,*Danfe*'`. Esperado: tudo passa, sem alterar testes do DANFE.
- [ ] **Passo 7:** commit `feat(mdfe3): cria o gerador do DAMDFE com validação do XML`.

### Tarefa 2: Cabeçalho, código de barras, QR Code e protocolo

**Interfaces**
- Consome: `DanfeCanvas`, `DanfeFormatador`.
- Produz: `static void DamdfeCabecalho.desenhar(DanfeCanvas canvas, MDFProcessado mdfe, byte[] logo)`, registrado também em `cabecalhoDasFolhasSeguintes`.

- [ ] **Passo 1:** escrever `DamdfeCabecalhoTest`:
  - `deveImprimirIdentificacao`: contém `123654`, `999999999999999`, `87654321` e a chave formatada por `DanfeFormatador.chaveAcesso`;
  - `deveGerarQrCodeLegivel`: página a 300 dpi, o ZXing decodifica exatamente o `qrCodMDFe`;
  - `deveGerarCodigoDeBarrasLegivel`: o ZXing decodifica a chave de 44 posições;
  - `deveRespeitarMedidasMinimas`: conteúdo do QR Code com pelo menos 22 mm; barras com altura entre 15 e 25 mm e módulo de até 0,3 mm;
  - `deveImprimirAvisoSoEmHomologacao`: o texto exato da seção 2.5 aparece com `tpAmb` 2 e não com 1;
  - `deveGerarSemQrCode`: `setMdfInfoSuplementar(null)` não lança exceção;
  - `deveImprimirUnidadeDoPeso`: "(Kg)" com `cUnid` 01 e "(Ton)" com 02;
  - `deveImprimirCpfDoEmitente` e `deveImprimirCnpjAlfanumerico` (`AB999999999999`).
- [ ] **Passo 2:** rodar `mvn test -Dtest=DamdfeCabecalhoTest`. Esperado: falha.
- [ ] **Passo 3:** implementar. As barras ocupam 9 cm menos 20 módulos de margem clara, com 1,5 cm de altura; o QR Code tem 22 mm dentro de uma área livre de 25 mm.
- [ ] **Passo 4:** rodar de novo. Esperado: passa.
- [ ] **Passo 5:** commit `feat(mdfe3): desenha o cabeçalho, os códigos e o protocolo do DAMDFE`.

### Tarefa 3: Veículo, condutor, vale-pedágio e observações

**Interfaces**
- Consome: o cabeçalho das folhas seguintes registrado na Tarefa 2.
- Produz: `static void DamdfeRodoviario.desenhar(DanfeCanvas canvas, MDFInfo info)`.

- [ ] **Passo 1:** escrever `DamdfeRodoviarioTest`:
  - `deveImprimirTracaoEReboque`: placas distintas nos dois, com o RNTRC `55555555`;
  - `deveUsarRntrcDoEmitenteSemProprietario`: `prop` nulo imprime `87654321` na linha do veículo;
  - `deveImprimirCondutores`: três condutores, cada um com CPF e nome;
  - `deveImprimirValePedagio`: `999999`, com `CPFPg` quando não há `CNPJPg`;
  - `devePaginarSemPerderComprovantes`: 200 comprovantes distintos; cada um aparece exatamente uma vez, há mais de uma folha e todas trazem `123654`;
  - `deveImprimirObservacoes`: `infAdFisco` e `infCpl`;
  - `deveGerarSemGruposOpcionais`: `infANTT`, reboques e `infAdic` nulos não lançam exceção.
- [ ] **Passo 2:** rodar `mvn test -Dtest=DamdfeRodoviarioTest`. Esperado: falha.
- [ ] **Passo 3:** implementar, reservando a altura de cada linha com `canvas.garantir(float)`.
- [ ] **Passo 4:** rodar de novo. Esperado: passa.
- [ ] **Passo 5:** commit `feat(mdfe3): desenha o corpo rodoviário do DAMDFE`.

### Tarefa 4: Documentação e verificação final

- [ ] **Passo 1:** documentar no `README.md` o uso, as recusas e o que não é suportado.
- [ ] **Passo 2:** rodar `mvn clean package`. Esperado: `BUILD SUCCESS`.
- [ ] **Passo 3:** gerar um PDF com dados fictícios, comparar com o modelo 2.7.1 e ler os dois códigos no papel impresso.
- [ ] **Passo 4:** validação do responsável fiscal da W.Vetro.
- [ ] **Passo 5:** commit `docs: documenta a geração do DAMDFE` e PR com a label `feature`, citando o MOC 3.00B, Anexo II.

### Opcional: contingência (seções 2.4 e 2.7.2)

Só entra se for aprovada. Aceitaria o `MDFe` ainda sem protocolo e incluiria:
- na área do protocolo, o destaque "EMISSÃO EM CONTINGÊNCIA" e o aviso de autorização em 168 horas, com data e hora;
- o quadro "Informações da Composição da Carga", com a chave de cada CT-e, NF-e ou MDF-e, a unidade de transporte e a unidade de carga. O XSD permite até 20.000 documentos por tipo em cada município, então a paginação precisa de teste próprio.

## Riscos

| Risco | Tratamento |
|---|---|
| Nota Técnica posterior muda o DAMDFE | Tarefa 0, passo 2, antes de programar |
| Regressão no DANFE | Só visibilidade e um método novo; testes do DANFE rodam sem alteração |
| Conflito com o repositório `upstream` | Classes do DANFE ficam no mesmo pacote; diferença mínima |
| Classes internas viram API pública | Javadoc de uso interno |
| Leitura não estrita ignora tags desconhecidas | O PDF não acusa o que não imprimiu; citar no README |

**Reversão:** a mudança é aditiva. Reverter o PR remove o DAMDFE sem afetar emissão, eventos ou DANFE. Não há banco de dados nem ambiente de produção envolvidos.

## Critérios de conclusão

- PDF de um `mdfeProc` rodoviário autorizado, em A4 retrato, com todos os blocos da seção 2.7.1.
- Código de barras e QR Code nas medidas do manual e lidos nos testes e no papel.
- Build completo passando, sem alteração nos testes do DANFE (linha de base em 22/12/2026: 208 testes de DANFE e `MDFProcessado`).
- Aprovação técnica do PR e validação do responsável fiscal.
