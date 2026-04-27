/*     */ package br.com.eldorado.corpem.services;
/*     */ 
/*     */ import br.com.eldorado.corpem.dao.ConfiguracaoDAO;
/*     */ import br.com.eldorado.corpem.dao.FilaDAO;
/*     */ import br.com.eldorado.corpem.dao.NotaPedidoDAO;
/*     */ import br.com.eldorado.corpem.dao.ParceiroDAO;
/*     */ import br.com.eldorado.corpem.utils.Utils;
/*     */ import br.com.sankhya.jape.EntityFacade;
/*     */ import br.com.sankhya.jape.bmp.PersistentLocalEntity;
/*     */ import br.com.sankhya.jape.dao.JdbcWrapper;
/*     */ import br.com.sankhya.jape.sql.NativeSql;
/*     */ import br.com.sankhya.jape.util.FinderWrapper;
/*     */ import br.com.sankhya.jape.vo.DynamicVO;
/*     */ import br.com.sankhya.jape.vo.EntityVO;
/*     */ import br.com.sankhya.modelcore.util.EntityFacadeFactory;
/*     */ import com.sankhya.util.JdbcUtils;
/*     */ import com.sankhya.util.TimeUtils;
/*     */ import java.math.BigDecimal;
/*     */ import java.sql.ResultSet;
/*     */ import java.time.format.DateTimeFormatter;
/*     */ import java.util.Collection;
/*     */ import org.json.JSONObject;
/*     */ 
/*     */ 
/*     */ public class NFCompraService
/*     */ {
/*  27 */   private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
/*     */   
/*     */   public static void send(DynamicVO cadastroVO, BigDecimal seqFila) throws Exception {
/*     */     try {
/*  31 */       DynamicVO configVO = ConfiguracaoDAO.get();
/*  32 */       String uri = configVO.asString("URL");
/*  33 */       CallService service = new CallService();
/*  34 */       StringBuilder json = new StringBuilder();
/*  35 */       json.append("{");
/*  36 */       json.append("\"CORPEM_ERP_DOC_ENT\": {\n");
/*  37 */       json.append("\"CGCCLIWMS\":\"" + configVO.asString("CNPJ") + "\",\n");
/*  38 */       DynamicVO parceiro = ParceiroDAO.get(cadastroVO.asBigDecimal("CODPARC"));
/*  39 */       json.append("\"CGCREM\":\"" + parceiro.asString("CGC_CPF") + "\",\n");
/*  40 */       json.append("\"OBSRESDP\":\"" + parceiro.asString("NOMEPARC") + " - " + parceiro.asString("CGC_CPF") + "\",\n");
/*  41 */       json.append("\"TPDESTNF\":\"2\",\n");
/*  42 */       json.append("\"DEV\":\"0\",\n");
/*  43 */       json.append("\"NUMNF\":\"" + cadastroVO.asBigDecimal("NUMNOTA").toString() + "\",\n");
/*  44 */       json.append("\"SERIENF\":\"" + cadastroVO.asString("SERIENOTA").toString() + "\",\n");
/*  45 */       json.append("\"DTEMINF\":\"" + TimeUtils.clearTime(cadastroVO.asTimestamp("DTNEG")).toLocalDateTime().format(FORMATTER) + "\",\n");
/*  46 */       json.append("\"VLTOTALNF\":\"" + totalItems(cadastroVO.asBigDecimal("NUNOTA")).toString() + "\",\n");
/*  47 */       json.append(("\"NUMPEDCLI\":\"" + cadastroVO.asString("NUMPEDIDO2") == null) ? "" : (String.valueOf(cadastroVO.asString("NUMPEDIDO2")) + "\",\n"));
/*  48 */       json.append("\"CHAVENF\":\"" + cadastroVO.asString("CHAVENFE").toString() + "\",\n");
/*  49 */       json.append("\"CHAVENF_DEV\":\"\",\n");
/*  50 */       json.append("\"ITENS\": [");
/*  51 */       String queryPk = "NUNOTA=" + cadastroVO.asBigDecimalOrZero("NUNOTA").toString();
/*  52 */       FinderWrapper f = new FinderWrapper("ItemNota", queryPk);
/*  53 */       EntityFacade dwf = EntityFacadeFactory.getDWFFacade();
/*  54 */       Collection<PersistentLocalEntity> rPLES = dwf.findByDynamicFinder(f);
/*  55 */       for (PersistentLocalEntity rPLE : rPLES) {
/*  56 */         EntityVO rEVO = rPLE.getValueObject();
/*  57 */         DynamicVO rVO = (DynamicVO)rEVO;
/*  58 */         json.append("{\n");
/*  59 */         json.append("\"NUMSEQ\":\"" + rVO.asBigDecimal("SEQUENCIA").toString() + "\",\n");
/*  60 */         json.append("\"CODPROD\":\"" + rVO.asBigDecimal("CODPROD").toString() + "\",\n");
/*  61 */         json.append("\"QTPROD\":\"" + rVO.asBigDecimal("QTDNEG").toString() + "\",\n");
/*  62 */         json.append("\"VLTOTPROD\":\"" + rVO.asBigDecimal("VLRTOT").toString() + "\",\n");
/*  63 */         json.append("\"NUMSEQ_DEV\":\"\"\n");
/*  64 */         json.append("},\n");
/*     */       } 
/*  66 */       json.append("]");
/*  67 */       json.append("}");
/*  68 */       json.append("}");
/*  69 */       service.setBody(json.toString());
/*  70 */       service.setMethod("POST");
/*  71 */       service.setUri(uri);
/*  72 */       String response = service.fire();
/*  73 */       FilaDAO.setPayload(seqFila, json.toString());
/*  74 */       FilaDAO.setResponse(seqFila, response);
/*  75 */       JSONObject respObject = new JSONObject(response);
/*  76 */       NotaPedidoDAO.updateStatusSeparacao(cadastroVO.asBigDecimalOrZero("NUNOTA"), "P");
/*  77 */       if (respObject.has("CORPEM_WS_ERRO")) {
/*  78 */         throw new Exception(respObject.getString("CORPEM_WS_ERRO"));
/*     */       }
/*     */     }
/*  81 */     catch (Exception e) {
/*  82 */       e.printStackTrace();
/*  83 */       throw new Exception(e.getMessage());
/*     */     } 
/*     */   }
/*     */   
/*     */   public static void sendDev(DynamicVO cadastroVO, BigDecimal seqFila) throws Exception {
/*     */     try {
/*  89 */       DynamicVO configVO = ConfiguracaoDAO.get();
/*  90 */       String uri = configVO.asString("URL");
/*  91 */       CallService service = new CallService();
/*  92 */       StringBuilder json = new StringBuilder();
/*  93 */       json.append("{");
/*  94 */       json.append("\"CORPEM_ERP_DOC_ENT\": {\n");
/*  95 */       json.append("\"CGCCLIWMS\":\"" + configVO.asString("CNPJ") + "\",\n");
/*  96 */       DynamicVO parceiro = ParceiroDAO.get(cadastroVO.asBigDecimal("CODPARC"));
/*  97 */       json.append("\"CGCREM\":\"" + parceiro.asString("CGC_CPF") + "\",\n");
/*  98 */       json.append("\"OBSRESDP\":\"" + parceiro.asString("NOMEPARC") + " - " + parceiro.asString("CGC_CPF") + "\",\n");
/*  99 */       json.append("\"TPDESTNF\":\"2\",\n");
/* 100 */       json.append("\"DEV\":\"1\",\n");
/* 101 */       json.append("\"NUMNF\":\"" + cadastroVO.asBigDecimal("NUMNOTA") + "\",\n");
/* 102 */       json.append("\"SERIENF\":\"" + cadastroVO.asString("SERIENOTA").toString() + "\",\n");
/* 103 */       json.append("\"DTEMINF\":\"" + TimeUtils.clearTime(cadastroVO.asTimestamp("DTNEG")).toLocalDateTime().format(FORMATTER) + "\",\n");
/* 104 */       json.append("\"VLTOTALNF\":\"" + totalItems(cadastroVO.asBigDecimal("NUNOTA")).toString() + "\",\n");
/* 105 */       json.append(("\"NUMPEDCLI\":\"" + cadastroVO.asString("NUMPEDIDO2") == null) ? "" : (String.valueOf(cadastroVO.asString("NUMPEDIDO2")) + "\",\n"));
/* 106 */       json.append("\"CHAVENF\":\"" + cadastroVO.asString("CHAVENFE").toString() + "\",\n");
/* 107 */       json.append("\"CHAVENF_DEV\":\"" + cadastroVO.asString("CHAVENFEREF").toString() + "\",\n");
/* 108 */       json.append("\"ITENS\": [");
/* 109 */       String queryPk = "NUNOTA=" + cadastroVO.asBigDecimalOrZero("NUNOTA").toString();
/* 110 */       FinderWrapper f = new FinderWrapper("ItemNota", queryPk);
/* 111 */       EntityFacade dwf = EntityFacadeFactory.getDWFFacade();
/* 112 */       Collection<PersistentLocalEntity> rPLES = dwf.findByDynamicFinder(f);
/* 113 */       for (PersistentLocalEntity rPLE : rPLES) {
/* 114 */         EntityVO rEVO = rPLE.getValueObject();
/* 115 */         DynamicVO rVO = (DynamicVO)rEVO;
/* 116 */         json.append("{\n");
/* 117 */         json.append("\"NUMSEQ\":\"" + rVO.asBigDecimal("SEQUENCIA").toString() + "\",\n");
/* 118 */         json.append("\"CODPROD\":\"" + rVO.asBigDecimal("CODPROD").toString() + "\",\n");
/* 119 */         json.append("\"QTPROD\":\"" + rVO.asBigDecimal("QTDNEG").toString() + "\",\n");
/* 120 */         json.append("\"VLTOTPROD\":\"" + rVO.asBigDecimal("VLRTOT").toString() + "\",\n");
/* 121 */         json.append("\"NUMSEQ_DEV\":\"" + Utils.getSequencia(rVO.asBigDecimal("NUNOTA"), rVO.asBigDecimal("SEQUENCIA")).toString() + "\",\n");
/* 122 */         json.append("},\n");
/*     */       } 
/* 124 */       json.append("]");
/* 125 */       json.append("}");
/* 126 */       json.append("}");
/* 127 */       service.setBody(json.toString());
/* 128 */       service.setMethod("POST");
/* 129 */       service.setUri(uri);
/* 130 */       String response = service.fire();
/* 131 */       FilaDAO.setPayload(seqFila, json.toString());
/* 132 */       FilaDAO.setResponse(seqFila, response);
/* 133 */       JSONObject respObject = new JSONObject(response);
/* 134 */       NotaPedidoDAO.updateStatusSeparacao(cadastroVO.asBigDecimalOrZero("NUNOTA"), "P");
/* 135 */       if (respObject.has("CORPEM_WS_ERRO")) {
/* 136 */         throw new Exception(respObject.getString("CORPEM_WS_ERRO"));
/*     */       }
/*     */     }
/* 139 */     catch (Exception e) {
/* 140 */       e.printStackTrace();
/* 141 */       throw new Exception(e.getMessage());
/*     */     } 
/*     */   }
/*     */   
/*     */   private static BigDecimal totalItems(BigDecimal nunota) {
/* 146 */     JdbcWrapper jdbc = null;
/* 147 */     EntityFacade dwfEntityFacade = EntityFacadeFactory.getDWFFacade();
/* 148 */     jdbc = dwfEntityFacade.getJdbcWrapper();
/* 149 */     NativeSql sql = null;
/* 150 */     ResultSet rs = null;
/*     */     try {
/* 152 */       sql = new NativeSql(jdbc);
/* 153 */       sql.appendSql("SELECT sum(VLRTOT) as total FROM TGFITE WHERE nunota=" + nunota);
/* 154 */       rs = sql.executeQuery();
/* 155 */       if (rs.next()) {
/* 156 */         return rs.getBigDecimal("total");
/*     */       }
/* 158 */     } catch (Exception e1) {
/* 159 */       e1.printStackTrace();
/*     */     } finally {
/* 161 */       JdbcUtils.closeResultSet(rs);
/* 162 */       NativeSql.releaseResources(sql);
/*     */     } 
/* 164 */     return BigDecimal.ZERO;
/*     */   }
/*     */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\services\NFCompraService.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */