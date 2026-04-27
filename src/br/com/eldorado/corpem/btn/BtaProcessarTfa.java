/*     */ package br.com.eldorado.corpem.btn;
/*     */ 
/*     */ import br.com.eldorado.corpem.dao.FilaDAO;
/*     */ import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
/*     */ import br.com.sankhya.extensions.actionbutton.ContextoAcao;
/*     */ import br.com.sankhya.extensions.actionbutton.Registro;
/*     */ import br.com.sankhya.jape.EntityFacade;
/*     */ import br.com.sankhya.jape.core.JapeSession;
/*     */ import br.com.sankhya.jape.util.JapeSessionContext;
/*     */ import br.com.sankhya.jape.vo.DynamicVO;
/*     */ import br.com.sankhya.jape.wrapper.JapeFactory;
/*     */ import br.com.sankhya.mgecomercial.model.centrais.cac.CACSPBean;
/*     */ import br.com.sankhya.modelcore.auth.AuthenticationInfo;
/*     */ import br.com.sankhya.modelcore.util.EntityFacadeFactory;
/*     */ import br.com.sankhya.ws.ServiceContext;
/*     */ import java.math.BigDecimal;
/*     */ import java.util.Collection;
/*     */ import java.util.LinkedHashMap;
/*     */ import java.util.Map;
/*     */ import org.jdom.Content;
/*     */ import org.jdom.Element;
/*     */ import org.jdom.output.Format;
/*     */ import org.jdom.output.XMLOutputter;
/*     */ import org.json.JSONArray;
/*     */ import org.json.JSONObject;
/*     */ 
/*     */ public class BtaProcessarTfa
/*     */   implements AcaoRotinaJava {
/*     */   private static final String CLIENT_EVENT = "br.com.eldorado.corpem.atualizar.controles.wms";
/*     */   private static final String LOTE_PADRAO = "001";
/*     */   
/*     */   public void doAction(final ContextoAcao contextoAcao) throws Exception {
/*  33 */     final Registro[] registros = contextoAcao.getLinhas();
/*     */     
/*  35 */     EntityFacade dwfFacade = EntityFacadeFactory.getDWFFacade();
/*  36 */     JapeSession.SessionHandle hnd = JapeSession.open();
/*  37 */     JapeSessionContext.putProperty("br.com.sankhya.com.CentralCompraVenda", Boolean.TRUE);
/*  38 */     JapeSessionContext.putProperty("ItemNota.incluindo.alterando.pela.central", Boolean.TRUE);
/*     */     
/*  40 */     hnd.execWithTX(new JapeSession.TXBlock() {
/*     */           public void doWithTx() throws Exception {
/*  42 */             for (Registro linha : registros) {
/*  43 */               BtaProcessarTfa.this.processarRegistro(contextoAcao, linha);
/*     */             }
/*     */           }
/*     */         });
/*     */     
/*  48 */     JapeSession.close(hnd);
/*  49 */     contextoAcao.setMensagemRetorno("TFA processada com sucesso!");
/*     */   }
/*     */   
/*     */   private void processarRegistro(ContextoAcao contextoAcao, Registro linha) throws Exception {
/*  53 */     if (!registroValido(linha)) {
/*  54 */       contextoAcao.mostraErro("Acao permitida apenas para CADASTRO=AV, TIPINT=IN e STATUS diferente de S.");
/*     */       
/*     */       return;
/*     */     } 
/*  58 */     BigDecimal idFila = toBigDecimal(linha.getCampo("ID"));
/*     */     try {
/*  60 */       String payload = getPayload(linha);
/*  61 */       if (payload == null || payload.trim().isEmpty()) {
/*  62 */         throw new Exception("Payload nao informado.");
/*     */       }
/*     */       
/*  65 */       JSONObject payloadJson = new JSONObject(payload);
/*  66 */       JSONObject corpo = payloadJson.optJSONObject("CORPEM_WMS_FECHA_DE");
/*  67 */       if (corpo == null) {
/*  68 */         throw new Exception("Payload invalido: CORPEM_WMS_FECHA_DE nao encontrado.");
/*     */       }
/*     */       
/*  71 */       JSONArray itens = corpo.optJSONArray("ITEMS");
/*  72 */       if (itens == null) {
/*  73 */         throw new Exception("Payload invalido: ITEMS nao encontrado.");
/*     */       }
/*     */       
/*  76 */       BigDecimal nunota = resolveNunota(linha, corpo);
/*  77 */       Map<BigDecimal, LoteInfo> lotesPorSequencia = mapearLotes(itens);
/*  78 */       executarDesmembramento(nunota, lotesPorSequencia);
/*  79 */       String log = montarLogFaltasAvarias(lotesPorSequencia);
/*  80 */       FilaDAO.update(idFila, "S", log);
/*  81 */     } catch (Exception e) {
/*  82 */       if (idFila != null) {
/*  83 */         FilaDAO.update(idFila, "E", e.getMessage());
/*     */       }
/*  85 */       throw e;
/*     */     } 
/*     */   }
/*     */   
/*     */   private boolean registroValido(Registro linha) {
/*  90 */     String cadastro = String.valueOf(linha.getCampo("CADASTRO"));
/*  91 */     String tipint = String.valueOf(linha.getCampo("TIPINT"));
/*  92 */     String status = String.valueOf(linha.getCampo("STATUS"));
/*  93 */     return ("AV".equalsIgnoreCase(cadastro) && "IN"
/*  94 */       .equalsIgnoreCase(tipint) && 
/*  95 */       !"S".equalsIgnoreCase(status));
/*     */   }
/*     */   
/*     */   private BigDecimal resolveNunota(Registro linha, JSONObject corpo) throws Exception {
/*  99 */     BigDecimal codigo = parseBigDecimalSafe(linha.getCampo("CODIGO"));
/* 100 */     if (codigo != null) {
/* 101 */       return codigo;
/*     */     }
/*     */     
/* 104 */     String chave = corpo.optString("CHAVENFE", "").trim();
/* 105 */     if (!chave.isEmpty()) {
/* 106 */       return buscarNunotaPorChave(chave);
/*     */     }
/*     */     
/* 109 */     String numNf = corpo.optString("NUMNF", "").trim();
/* 110 */     String serieNf = corpo.optString("SERIENF", "").trim();
/* 111 */     if (!numNf.isEmpty() && !serieNf.isEmpty()) {
/* 112 */       return buscarNunotaPorNumeroSerie(numNf, serieNf);
/*     */     }
/*     */     
/* 115 */     throw new Exception("Nao foi possivel identificar a NUNOTA (CODIGO/CHAVENFE/NUMNF+SERIENF).");
/*     */   }
/*     */ 
/*     */   
/*     */   private BigDecimal buscarNunotaPorChave(String chave) throws Exception {
/* 120 */     Collection<DynamicVO> resultados = JapeFactory.dao("CabecalhoNota").find("CHAVENFE = ?", new Object[] { chave });
/* 121 */     if (resultados.isEmpty()) {
/* 122 */       throw new Exception("Nota nao encontrada para CHAVENFE=" + chave);
/*     */     }
/* 124 */     return ((DynamicVO)resultados.stream().findFirst().get()).asBigDecimal("NUNOTA");
/*     */   }
/*     */   
/*     */   private BigDecimal buscarNunotaPorNumeroSerie(String numNf, String serieNf) throws Exception {
/* 128 */     BigDecimal numNota = parseBigDecimalSafe(numNf);
/* 129 */     if (numNota == null) {
/* 130 */       throw new Exception("NUMNF invalido: " + numNf);
/*     */     }
/*     */ 
/*     */     
/* 134 */     Collection<DynamicVO> resultados = JapeFactory.dao("CabecalhoNota").find("NUMNOTA = ? AND SERIENOTA = ?", new Object[] { numNota, serieNf });
/* 135 */     if (resultados.isEmpty()) {
/* 136 */       throw new Exception("Nota nao encontrada para NUMNF=" + numNf + " e SERIENF=" + serieNf);
/*     */     }
/* 138 */     return ((DynamicVO)resultados.stream().findFirst().get()).asBigDecimal("NUNOTA");
/*     */   }
/*     */   
/*     */   private Map<BigDecimal, LoteInfo> mapearLotes(JSONArray itens) throws Exception {
/* 142 */     Map<BigDecimal, LoteInfo> lotes = new LinkedHashMap<>();
/* 143 */     for (int i = 0; i < itens.length(); i++) {
/* 144 */       JSONObject item = itens.getJSONObject(i);
/* 145 */       BigDecimal sequencia = parseBigDecimal(item, "NUMSEQ");
/* 146 */       BigDecimal qtProd = parseBigDecimal(item, "QTPROD");
/* 147 */       BigDecimal qtFalta = parseBigDecimal(item, "QTFALTA");
/* 148 */       BigDecimal qtAvaria = parseBigDecimal(item, "QTAVARIA");
/* 149 */       String dtVal = item.optString("DTVEN", "");
/*     */       
/* 151 */       if (sequencia == null) {
/* 152 */         throw new Exception("Item com NUMSEQ ausente no payload.");
/*     */       }
/*     */       
/* 155 */       BigDecimal falta = (qtFalta != null) ? qtFalta : BigDecimal.ZERO;
/* 156 */       BigDecimal avaria = (qtAvaria != null) ? qtAvaria : BigDecimal.ZERO;
/* 157 */       BigDecimal quantidadeBase = (qtProd != null) ? qtProd : BigDecimal.ZERO;
/* 158 */       BigDecimal quantidadeFinal = quantidadeBase.subtract(falta).subtract(avaria);
/*     */       
/* 160 */       LoteInfo info = lotes.getOrDefault(sequencia, new LoteInfo());
/* 161 */       info.quantidade = info.quantidade.add(quantidadeFinal);
/* 162 */       if (info.dtVal == null || info.dtVal.isEmpty()) {
/* 163 */         info.dtVal = dtVal;
/*     */       }
/* 165 */       info.falta = info.falta.add(falta);
/* 166 */       info.avaria = info.avaria.add(avaria);
/* 167 */       lotes.put(sequencia, info);
/*     */     } 
/* 169 */     return lotes;
/*     */   }
/*     */   
/*     */   private void executarDesmembramento(BigDecimal nunota, Map<BigDecimal, LoteInfo> lotes) throws Exception {
/* 173 */     for (Map.Entry<BigDecimal, LoteInfo> entry : lotes.entrySet()) {
/* 174 */       LoteInfo info = entry.getValue();
/*     */       
/* 176 */       Element requestBody = new Element("requestBody");
/* 177 */       Element item = new Element("ITEM");
/* 178 */       Element lotesElement = new Element("LOTES");
/*     */       
/* 180 */       item.setAttribute("NUNOTA", nunota.toString());
/* 181 */       item.setAttribute("SEQUENCIA", ((BigDecimal)entry.getKey()).toString());
/*     */       
/* 183 */       Element lote = new Element("LOTE");
/* 184 */       lote.setAttribute("QTDNEG", info.quantidade.toString());
/* 185 */       lote.setAttribute("DTVAL", (info.dtVal != null) ? info.dtVal : "");
/* 186 */       lote.setAttribute("DTFAB", "");
/* 187 */       lote.setText("001");
/* 188 */       lotesElement.addContent((Content)lote);
/*     */       
/* 190 */       item.addContent((Content)lotesElement);
/* 191 */       requestBody.addContent((Content)item);
/* 192 */       requestBody.addContent((Content)(new Element("clientEvent")).setText("br.com.eldorado.corpem.atualizar.controles.wms"));
/*     */       
/* 194 */       ServiceContext serviceContext = new ServiceContext(null);
/* 195 */       serviceContext.setAutentication(AuthenticationInfo.getCurrent());
/* 196 */       serviceContext.makeCurrent();
/* 197 */       serviceContext.setRequestBody(requestBody);
/*     */       
/* 199 */       XMLOutputter outputter = new XMLOutputter(Format.getPrettyFormat());
/* 200 */       String xmlString = outputter.outputString(requestBody);
/* 201 */       System.out.println(xmlString);
/*     */       
/* 203 */       CACSPBean central = new CACSPBean();
/* 204 */       central.desmembrarItem(serviceContext);
/*     */     } 
/*     */   }
/*     */   
/*     */   private String montarLogFaltasAvarias(Map<BigDecimal, LoteInfo> lotes) {
/* 209 */     StringBuilder log = new StringBuilder();
/* 210 */     for (Map.Entry<BigDecimal, LoteInfo> entry : lotes.entrySet()) {
/* 211 */       LoteInfo info = entry.getValue();
/* 212 */       if (info.falta.compareTo(BigDecimal.ZERO) == 0 && info.avaria.compareTo(BigDecimal.ZERO) == 0) {
/*     */         continue;
/*     */       }
/* 215 */       if (log.length() == 0) {
/* 216 */         log.append("Faltas/Avarias: ");
/*     */       }
/* 218 */       log.append("SEQUENCIA=")
/* 219 */         .append(entry.getKey())
/* 220 */         .append(" falta=")
/* 221 */         .append(info.falta)
/* 222 */         .append(" avaria=")
/* 223 */         .append(info.avaria)
/* 224 */         .append("; ");
/*     */     } 
/* 226 */     return (log.length() == 0) ? "Sucesso" : log.toString().trim();
/*     */   }
/*     */   
/*     */   private BigDecimal parseBigDecimal(JSONObject item, String campo) {
/* 230 */     Object valor = item.opt(campo);
/* 231 */     if (valor == null) {
/* 232 */       return null;
/*     */     }
/* 234 */     String texto = valor.toString().trim();
/* 235 */     if (texto.isEmpty()) {
/* 236 */       return null;
/*     */     }
/* 238 */     return parseBigDecimalSafe(texto);
/*     */   }
/*     */   
/*     */   private BigDecimal parseBigDecimalSafe(Object valor) {
/* 242 */     if (valor == null) {
/* 243 */       return null;
/*     */     }
/* 245 */     String texto = valor.toString().trim();
/* 246 */     if (texto.isEmpty()) {
/* 247 */       return null;
/*     */     }
/*     */     try {
/* 250 */       return new BigDecimal(texto.replace(",", "."));
/* 251 */     } catch (Exception e) {
/* 252 */       return null;
/*     */     } 
/*     */   }
/*     */   
/*     */   private String getPayload(Registro linha) {
/* 257 */     Object payload = linha.getCampo("PAYLOAD");
/* 258 */     if (payload instanceof char[]) {
/* 259 */       return new String((char[])payload);
/*     */     }
/* 261 */     return (payload != null) ? payload.toString() : null;
/*     */   }
/*     */   
/*     */   private BigDecimal toBigDecimal(Object valor) {
/* 265 */     if (valor instanceof BigDecimal) {
/* 266 */       return (BigDecimal)valor;
/*     */     }
/* 268 */     if (valor == null) {
/* 269 */       return null;
/*     */     }
/* 271 */     return new BigDecimal(valor.toString());
/*     */   }
/*     */   
/*     */   private static class LoteInfo {
/* 275 */     private BigDecimal quantidade = BigDecimal.ZERO; private LoteInfo() {}
/* 276 */     private BigDecimal falta = BigDecimal.ZERO;
/* 277 */     private BigDecimal avaria = BigDecimal.ZERO;
/*     */     private String dtVal;
/*     */   }
/*     */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\btn\BtaProcessarTfa.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */