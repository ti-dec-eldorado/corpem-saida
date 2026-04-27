/*     */ package br.com.eldorado.corpem.btn;
/*     */ 
/*     */ import br.com.eldorado.corpem.dao.FilaDAO;
/*     */ import br.com.eldorado.corpem.dao.NotaPedidoDAO;
/*     */ import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
/*     */ import br.com.sankhya.extensions.actionbutton.ContextoAcao;
/*     */ import br.com.sankhya.extensions.actionbutton.Registro;
/*     */ import br.com.sankhya.jape.EntityFacade;
/*     */ import br.com.sankhya.jape.dao.JdbcWrapper;
/*     */ import br.com.sankhya.jape.sql.NativeSql;
/*     */ import br.com.sankhya.jape.vo.DynamicVO;
/*     */ import br.com.sankhya.jape.wrapper.JapeFactory;
/*     */ import br.com.sankhya.modelcore.util.EntityFacadeFactory;
/*     */ import java.math.BigDecimal;
/*     */ import java.util.Collection;
/*     */ import java.util.LinkedHashMap;
/*     */ import java.util.Map;
/*     */ import org.json.JSONArray;
/*     */ import org.json.JSONObject;
/*     */ 
/*     */ public class BtaProcessarSeparacao
/*     */   implements AcaoRotinaJava
/*     */ {
/*     */   public void doAction(ContextoAcao contextoAcao) throws Exception {
/*  25 */     Registro[] registros = contextoAcao.getLinhas();
/*     */     
/*  27 */     for (Registro linha : registros) {
/*  28 */       if (!registroValido(linha)) {
/*  29 */         contextoAcao.mostraErro("Acao permitida apenas para CADASTRO=CS, TIPINT=IN e STATUS diferente de S.");
/*     */         
/*     */         return;
/*     */       } 
/*  33 */       BigDecimal idFila = toBigDecimal(linha.getCampo("ID"));
/*     */       try {
/*  35 */         String payload = getPayload(linha);
/*  36 */         if (payload == null || payload.trim().isEmpty()) {
/*  37 */           throw new Exception("Payload nao informado.");
/*     */         }
/*     */         
/*  40 */         JSONObject payloadJson = new JSONObject(payload);
/*  41 */         JSONObject corpo = payloadJson.optJSONObject("CORPEM_WMS_CONF_SEP");
/*  42 */         if (corpo == null) {
/*  43 */           throw new Exception("Payload invalido: CORPEM_WMS_CONF_SEP nao encontrado.");
/*     */         }
/*     */         
/*  46 */         JSONArray itens = corpo.optJSONArray("ITENS");
/*  47 */         if (itens == null) {
/*  48 */           throw new Exception("Payload invalido: ITENS nao encontrado.");
/*     */         }
/*     */         
/*  51 */         BigDecimal nunota = resolveNunota(linha, corpo);
/*  52 */         Map<BigDecimal, BigDecimal> quantidades = mapearQuantidadesSeparacao(itens);
/*  53 */         atualizarItens(nunota, quantidades);
/*     */         
/*  55 */         FilaDAO.update(idFila, "S", "Sucesso");
/*  56 */         NotaPedidoDAO.updateStatusSeparacao(nunota, "C");
/*  57 */       } catch (Exception e) {
/*  58 */         if (idFila != null) {
/*  59 */           FilaDAO.update(idFila, "E", e.getMessage());
/*     */         }
/*  61 */         throw e;
/*     */       } 
/*     */     } 
/*     */     
/*  65 */     contextoAcao.setMensagemRetorno("Separacao processada com sucesso!");
/*     */   }
/*     */   
/*     */   private boolean registroValido(Registro linha) {
/*  69 */     String cadastro = String.valueOf(linha.getCampo("CADASTRO"));
/*  70 */     String tipint = String.valueOf(linha.getCampo("TIPINT"));
/*  71 */     String status = String.valueOf(linha.getCampo("STATUS"));
/*  72 */     return ("CS".equalsIgnoreCase(cadastro) && "IN"
/*  73 */       .equalsIgnoreCase(tipint) && 
/*  74 */       !"S".equalsIgnoreCase(status));
/*     */   }
/*     */   
/*     */   private BigDecimal resolveNunota(Registro linha, JSONObject corpo) throws Exception {
/*  78 */     Object codigo = linha.getCampo("CODIGO");
/*  79 */     if (codigo != null && !codigo.toString().trim().isEmpty()) {
/*  80 */       return new BigDecimal(codigo.toString());
/*     */     }
/*  82 */     String numPedCli = corpo.optString("NUMPEDCLI", "");
/*  83 */     if (!numPedCli.trim().isEmpty()) {
/*  84 */       return new BigDecimal(numPedCli);
/*     */     }
/*  86 */     throw new Exception("Nao foi possivel identificar a NUNOTA (CODIGO/NUMPEDCLI).");
/*     */   }
/*     */   
/*     */   private Map<BigDecimal, BigDecimal> mapearQuantidadesSeparacao(JSONArray itens) throws Exception {
/*  90 */     Map<BigDecimal, BigDecimal> quantidades = new LinkedHashMap<>();
/*  91 */     for (int i = 0; i < itens.length(); i++) {
/*  92 */       JSONObject item = itens.getJSONObject(i);
/*  93 */       BigDecimal sequencia = parseBigDecimal(item, "NUMSEQ");
/*  94 */       BigDecimal qtConf = parseBigDecimal(item, "QTCONF");
/*  95 */       if (sequencia == null || qtConf == null) {
/*  96 */         throw new Exception("Item com NUMSEQ/QTCONF ausente no payload.");
/*     */       }
/*  98 */       quantidades.merge(sequencia, qtConf, BigDecimal::add);
/*     */     } 
/* 100 */     return quantidades;
/*     */   }
/*     */   
/*     */   private void atualizarItens(BigDecimal nunota, Map<BigDecimal, BigDecimal> quantidades) throws Exception {
/* 104 */     EntityFacade dwf = EntityFacadeFactory.getDWFFacade();
/* 105 */     JdbcWrapper jdbc = dwf.getJdbcWrapper();
/*     */     
/* 107 */     for (Map.Entry<BigDecimal, BigDecimal> entry : quantidades.entrySet()) {
/*     */       
/* 109 */       Collection<DynamicVO> resultados = JapeFactory.dao("ItemNota").find("NUNOTA = ? AND SEQUENCIA = ?", new Object[] { nunota, entry.getKey() });
/* 110 */       if (resultados.isEmpty()) {
/* 111 */         throw new Exception("Item nao encontrado para SEQUENCIA=" + entry.getKey() + ".");
/*     */       }
/* 113 */       DynamicVO itemVO = resultados.stream().findFirst().get();
/* 114 */       BigDecimal valorUnitario = itemVO.asBigDecimalOrZero("VLRUNIT");
/* 115 */       BigDecimal valorTotal = ((BigDecimal)entry.getValue()).multiply(valorUnitario);
/* 116 */       NativeSql update = null;
/*     */       try {
/* 118 */         update = new NativeSql(jdbc);
/* 119 */         update.appendSql("UPDATE TGFITE SET QTDNEG = ?, VLRTOT = ? WHERE NUNOTA = ? AND SEQUENCIA = ?");
/* 120 */         update.addParameter(entry.getValue());
/* 121 */         update.addParameter(valorTotal);
/* 122 */         update.addParameter(nunota);
/* 123 */         update.addParameter(entry.getKey());
/* 124 */         update.executeUpdate();
/*     */       } finally {
/*     */         
/* 127 */         NativeSql.releaseResources(update);
/*     */       } 
/*     */     } 
/*     */   }
/*     */   
/*     */   private BigDecimal parseBigDecimal(JSONObject item, String campo) {
/* 133 */     Object valor = item.opt(campo);
/* 134 */     if (valor == null) {
/* 135 */       return null;
/*     */     }
/* 137 */     String texto = valor.toString().trim();
/* 138 */     if (texto.isEmpty()) {
/* 139 */       return null;
/*     */     }
/* 141 */     return new BigDecimal(texto.replace(",", "."));
/*     */   }
/*     */   
/*     */   private String getPayload(Registro linha) {
/* 145 */     Object payload = linha.getCampo("PAYLOAD");
/* 146 */     if (payload instanceof char[]) {
/* 147 */       return new String((char[])payload);
/*     */     }
/* 149 */     return (payload != null) ? payload.toString() : null;
/*     */   }
/*     */   
/*     */   private BigDecimal toBigDecimal(Object valor) {
/* 153 */     if (valor instanceof BigDecimal) {
/* 154 */       return (BigDecimal)valor;
/*     */     }
/* 156 */     if (valor == null) {
/* 157 */       return null;
/*     */     }
/* 159 */     return new BigDecimal(valor.toString());
/*     */   }
/*     */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\btn\BtaProcessarSeparacao.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */