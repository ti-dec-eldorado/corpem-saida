/*    */ package br.com.eldorado.corpem.services;
/*    */ 
/*    */ import br.com.eldorado.corpem.dao.ConfiguracaoDAO;
/*    */ import br.com.eldorado.corpem.dao.FilaDAO;
/*    */ import br.com.sankhya.jape.EntityFacade;
/*    */ import br.com.sankhya.jape.bmp.PersistentLocalEntity;
/*    */ import br.com.sankhya.jape.util.FinderWrapper;
/*    */ import br.com.sankhya.jape.vo.DynamicVO;
/*    */ import br.com.sankhya.jape.vo.EntityVO;
/*    */ import br.com.sankhya.modelcore.util.EntityFacadeFactory;
/*    */ import java.math.BigDecimal;
/*    */ import java.math.RoundingMode;
/*    */ import java.util.Collection;
/*    */ import org.json.JSONObject;
/*    */ 
/*    */ public class ProdutoService {
/*    */   public static void send(DynamicVO cadastroVO, BigDecimal seqFila) throws Exception {
/*    */     try {
/* 19 */       DynamicVO configVO = ConfiguracaoDAO.get();
/* 20 */       String uri = configVO.asString("URL");
/* 21 */       CallService service = new CallService();
/* 22 */       StringBuilder json = new StringBuilder();
/* 23 */       BigDecimal divisorCentimetro = BigDecimal.valueOf(100L);
/* 24 */       String altura = cadastroVO.asBigDecimalOrZero("ALTURA").divide(divisorCentimetro, 4, RoundingMode.HALF_UP).toPlainString();
/* 25 */       String largura = cadastroVO.asBigDecimalOrZero("LARGURA").divide(divisorCentimetro, 4, RoundingMode.HALF_UP).toPlainString();
/* 26 */       String comprimento = cadastroVO.asBigDecimalOrZero("ESPESSURA").divide(divisorCentimetro, 4, RoundingMode.HALF_UP).toPlainString();
/* 27 */       String tipoControleEstoque = cadastroVO.asString("TIPCONTEST").equals("L") ? "1" : "0";
/* 28 */       json.append("{");
/* 29 */       json.append("\"CORPEM_ERP_MERC\": {\n");
/* 30 */       json.append("\"CGCCLIWMS\":\"" + configVO.asString("CNPJ") + "\",\n");
/* 31 */       json.append("\"PRODUTOS\": [\n");
/* 32 */       json.append("{\n");
/* 33 */       json.append("\"CODPROD\":\"" + cadastroVO.asBigDecimal("CODPROD").toString() + "\",\n");
/* 34 */       json.append("\"NOMEPROD\":\"" + cadastroVO.asString("DESCRPROD") + "\",\n");
/* 35 */       json.append("\"IWS_ERP\": \"1\",\n");
/* 36 */       json.append("\"TPOLRET\": \"4\",\n");
/* 37 */       json.append("\"IAUTODTVEN\": \"0\",\n");
/* 38 */       json.append("\"QTDDPZOVEN\": \"\",\n");
/* 39 */       json.append("\"ILOTFAB\": \"" + tipoControleEstoque + "\",\n");
/* 40 */       json.append("\"IDTFAB\": \"" + tipoControleEstoque + "\",\n");
/* 41 */       json.append("\"IDTVEN\": \"" + tipoControleEstoque + "\",\n");
/* 42 */       json.append("\"INSER\": \"0\",\n");
/* 43 */       json.append("\"CODFAB\": \"\",\n");
/* 44 */       json.append("\"NOMEFAB\": \"\",\n");
/* 45 */       json.append("\"EMBALAGENS\": [\n");
/* 46 */       json.append("{\n");
/* 47 */       json.append("\"CODUNID\": \"" + cadastroVO.asString("CODVOL") + "\",\n");
/* 48 */       json.append("\"FATOR\": \"1\",\n");
/* 49 */       json.append("\"CODBARRA\": \"" + cadastroVO.asString("REFERENCIA") + "\",\n");
/* 50 */       json.append("\"PESOLIQ\": \"" + cadastroVO.asBigDecimalOrZero("PESOLIQ") + "\",\n");
/* 51 */       json.append("\"PESOBRU\": \"\",\n");
/* 52 */       json.append("\"ALT\":  \"" + altura + "\",\n");
/* 53 */       json.append("\"LAR\":  \"" + largura + "\",\n");
/* 54 */       json.append("\"COMP\":  \"" + comprimento + "\",\n");
/* 55 */       json.append("\"VOL\": \"\",\n");
/* 56 */       json.append("\"IEMB_ENT\": \"" + (cadastroVO.asString("CODVOLCOMPRA").equals(cadastroVO.asString("CODVOL")) ? "1" : "0") + "\",\n");
/* 57 */       json.append("\"IEMB_SAI\": \"1\"");
/* 58 */       json.append("}");
/* 59 */       String queryPk = "CODPROD=" + cadastroVO.asBigDecimalOrZero("CODPROD").toString();
/* 60 */       FinderWrapper f = new FinderWrapper("VolumeAlternativo", queryPk);
/* 61 */       EntityFacade dwf = EntityFacadeFactory.getDWFFacade();
/* 62 */       Collection<PersistentLocalEntity> rPLES = dwf.findByDynamicFinder(f);
/* 63 */       for (PersistentLocalEntity rPLE : rPLES) {
/* 64 */         EntityVO rEVO = rPLE.getValueObject();
/* 65 */         DynamicVO rVO = (DynamicVO)rEVO;
/* 66 */         if (rVO.asString("CODBARRA") != null) {
/* 67 */           json.append(",{\n");
/* 68 */           json.append("\"CODUNID\": \"" + rVO.asString("CODVOL") + "\",\n");
/* 69 */           json.append("\"FATOR\": \"" + rVO.asBigDecimal("QUANTIDADE") + "\",\n");
/* 70 */           json.append("\"CODBARRA\": \"" + rVO.asString("CODBARRA") + "\",\n");
/* 71 */           json.append("\"PESOLIQ\": \"" + cadastroVO.asBigDecimal("PESOLIQ").multiply(rVO.asBigDecimal("QUANTIDADE")) + "\",\n");
/* 72 */           json.append("\"PESOBRU\": \"\",\n");
/* 73 */           json.append("\"ALT\": \"\",\n");
/* 74 */           json.append("\"LAR\": \"\",\n");
/* 75 */           json.append("\"COMP\": \"\",\n");
/* 76 */           json.append("\"VOL\": \"\",\n");
/* 77 */           json.append("\"IEMB_ENT\": \"" + (cadastroVO.asString("CODVOLCOMPRA").equals(rVO.asString("CODVOL")) ? "1" : "0") + "\",\n");
/* 78 */           json.append("\"IEMB_SAI\": \"0\"");
/* 79 */           json.append("}");
/*    */         } 
/*    */       } 
/* 82 */       json.append("]");
/* 83 */       json.append("}");
/* 84 */       json.append("]");
/* 85 */       json.append("}");
/* 86 */       json.append("}");
/* 87 */       service.setBody(json.toString());
/* 88 */       service.setMethod("POST");
/* 89 */       service.setUri(uri);
/* 90 */       String response = service.fire();
/* 91 */       FilaDAO.setPayload(seqFila, json.toString());
/* 92 */       FilaDAO.setResponse(seqFila, response);
/* 93 */       JSONObject respObject = new JSONObject(response);
/* 94 */       if (respObject.has("CORPEM_WS_ERRO")) {
/* 95 */         throw new Exception(respObject.getString("CORPEM_WS_ERRO"));
/*    */       }
/* 97 */     } catch (Exception e) {
/* 98 */       e.printStackTrace();
/* 99 */       throw new Exception(e.getMessage());
/*    */     } 
/*    */   }
/*    */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\services\ProdutoService.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */