/*     */ package br.com.eldorado.corpem.services;
/*     */ 
/*     */ import br.com.eldorado.corpem.dao.ConfiguracaoDAO;
/*     */ import br.com.eldorado.corpem.dao.FilaDAO;
/*     */ import br.com.eldorado.corpem.dao.ParceiroDAO;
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
/*     */ public class NFVendaService
/*     */ {
/*  25 */   private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
/*     */   
/*     */   public static void send(DynamicVO cadastroVO, BigDecimal seqFila) throws Exception {
/*     */     try {
/*  29 */       DynamicVO configVO = ConfiguracaoDAO.get();
/*  30 */       String uri = configVO.asString("URL");
/*  31 */       CallService service = new CallService();
/*  32 */       StringBuilder json = new StringBuilder();
/*  33 */       json.append("{\n");
/*  34 */       json.append("\"CORPEM_ERP_CONF_NF\": {\n");
/*  35 */       json.append("\"CGCCLIWMS\":\"" + configVO.asString("CNPJ") + "\",\n");
/*  36 */       DynamicVO parceiro = ParceiroDAO.get(cadastroVO.asBigDecimal("CODPARC"));
/*  37 */       DynamicVO transportadora = ParceiroDAO.get(cadastroVO.asBigDecimal("CODPARCTRANSP"));
/*  38 */       json.append("\"CGCEMINF\":\"" + parceiro.asString("CGC_CPF") + "\",\n");
/*  39 */       json.append("\"NUMPEDCLI\":\"" + nunotaPedido(cadastroVO.asBigDecimal("NUNOTA")) + "\",\n");
/*  40 */       json.append("\"NUMNF\":\"" + cadastroVO.asBigDecimal("NUMNOTA").toString() + "\",\n");
/*  41 */       json.append("\"SERIENF\":\"" + cadastroVO.asString("SERIENOTA").toString() + "\",\n");
/*  42 */       json.append("\"DTEMINF\":\"" + TimeUtils.clearTime(cadastroVO.asTimestamp("DTNEG")).toLocalDateTime().format(FORMATTER) + "\",\n");
/*  43 */       json.append("\"VLTOTALNF\":\"" + cadastroVO.asBigDecimal("VLRNOTA").toString() + "\",\n");
/*  44 */       json.append("\"QTVOL\":\"" + cadastroVO.asBigDecimal("QTDVOL").toString() + "\",\n");
/*  45 */       json.append("\"CHAVENF\":\"" + cadastroVO.asString("CHAVENFE").toString() + "\",\n");
/*  46 */       json.append("\"CGCTRANSP\":\"" + transportadora.asString("CGC_CPF") + "\",\n");
/*  47 */       json.append("\"ITENS\": [");
/*  48 */       String queryPk = "NUNOTA=" + cadastroVO.asBigDecimalOrZero("NUNOTA").toString();
/*  49 */       FinderWrapper f = new FinderWrapper("ItemNota", queryPk);
/*  50 */       EntityFacade dwf = EntityFacadeFactory.getDWFFacade();
/*  51 */       Collection<PersistentLocalEntity> rPLES = dwf.findByDynamicFinder(f);
/*  52 */       for (PersistentLocalEntity rPLE : rPLES) {
/*  53 */         EntityVO rEVO = rPLE.getValueObject();
/*  54 */         DynamicVO rVO = (DynamicVO)rEVO;
/*  55 */         json.append("{\n");
/*  56 */         json.append("\"NUMSEQ\":\"" + rVO.asBigDecimal("SEQUENCIA").toString() + "\",\n");
/*  57 */         json.append("\"CODPROD\":\"" + rVO.asBigDecimal("CODPROD").toString() + "\",\n");
/*  58 */         json.append("\"QTPROD\":\"" + rVO.asBigDecimal("QTDNEG").toString() + "\",\n");
/*  59 */         json.append("},\n");
/*     */       } 
/*  61 */       json.append("]");
/*  62 */       json.append("}");
/*  63 */       json.append("}");
/*  64 */       service.setBody(json.toString());
/*  65 */       service.setMethod("POST");
/*  66 */       service.setUri(uri);
/*  67 */       String response = service.fire();
/*  68 */       FilaDAO.setPayload(seqFila, json.toString());
/*  69 */       FilaDAO.setResponse(seqFila, response);
/*  70 */       JSONObject respObject = new JSONObject(response);
/*  71 */       if (respObject.has("CORPEM_WS_ERRO")) {
/*  72 */         throw new Exception(respObject.getString("CORPEM_WS_ERRO"));
/*     */       }
/*     */     }
/*  75 */     catch (Exception e) {
/*  76 */       e.printStackTrace();
/*  77 */       throw new Exception(e.getMessage());
/*     */     } 
/*     */   }
/*     */   
/*     */   private static BigDecimal nunotaPedido(BigDecimal nunota) {
/*  82 */     JdbcWrapper jdbc = null;
/*  83 */     EntityFacade dwfEntityFacade = EntityFacadeFactory.getDWFFacade();
/*  84 */     jdbc = dwfEntityFacade.getJdbcWrapper();
/*  85 */     NativeSql sql = null;
/*  86 */     ResultSet rs = null;
/*     */     try {
/*  88 */       sql = new NativeSql(jdbc);
/*  89 */       sql.appendSql("SELECT distinct nunotaorig FROM TGFVAR WHERE nunota=" + nunota);
/*  90 */       rs = sql.executeQuery();
/*  91 */       if (rs.next()) {
/*  92 */         return rs.getBigDecimal("nunotaorig");
/*     */       }
/*  94 */     } catch (Exception e1) {
/*  95 */       e1.printStackTrace();
/*     */     } finally {
/*  97 */       JdbcUtils.closeResultSet(rs);
/*  98 */       NativeSql.releaseResources(sql);
/*     */     } 
/* 100 */     return BigDecimal.ZERO;
/*     */   }
/*     */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\services\NFVendaService.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */