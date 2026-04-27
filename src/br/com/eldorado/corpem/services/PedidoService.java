/*     */ package br.com.eldorado.corpem.services;
import br.com.eldorado.corpem.dao.BairroDAO;
import br.com.eldorado.corpem.dao.CidadeDAO;
/*     */ import br.com.eldorado.corpem.dao.ConfiguracaoDAO;
import br.com.eldorado.corpem.dao.EmpresaDAO;
import br.com.eldorado.corpem.dao.EnderecoDAO;
import br.com.eldorado.corpem.dao.EstadoDAO;
/*     */ import br.com.eldorado.corpem.dao.FilaDAO;
/*     */ import br.com.eldorado.corpem.dao.NotaPedidoDAO;
/*     */ import br.com.eldorado.corpem.dao.ParceiroDAO;
/*     */ import br.com.eldorado.corpem.dao.RegiaoDAO;
import br.com.eldorado.corpem.dao.VendedorDAO;
/*     */ import br.com.sankhya.jape.EntityFacade;
/*     */ import br.com.sankhya.jape.bmp.PersistentLocalEntity;
/*     */ import br.com.sankhya.jape.util.FinderWrapper;
/*     */ import br.com.sankhya.jape.vo.DynamicVO;
/*     */ import br.com.sankhya.jape.vo.EntityVO;
import br.com.sankhya.modelcore.util.EntityFacadeFactory;

/*     */ import com.sankhya.util.TimeUtils;
/*     */ import java.math.BigDecimal;
/*     */ import java.time.format.DateTimeFormatter;
/*     */ import java.util.Collection;
/*     */ import org.json.JSONObject;
/*     */ 
/*     */ public class PedidoService {
/*  19 */   private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
/*     */   
/*     */   public static void send(DynamicVO cadastroVO, BigDecimal seqFila) throws Exception {
/*     */     try {
/*  23 */       DynamicVO configVO = ConfiguracaoDAO.get();
/*  24 */       String uri = configVO.asString("URL");
/*  25 */       CallService service = new CallService();
/*  26 */       StringBuilder json = new StringBuilder();
/*  27 */       json.append("{");
/*  28 */       json.append("\"CORPEM_ERP_DOC_SAI\": {\n");
/*  29 */       json.append("\"CGCCLIWMS\":\"" + configVO.asString("CNPJ") + "\",\n");
/*  30 */       DynamicVO parceiro = ParceiroDAO.get(cadastroVO.asBigDecimal("CODPARC"));
/*  31 */       DynamicVO vendedor = VendedorDAO.get(cadastroVO.asBigDecimal("CODVEND"));
/*  32 */       DynamicVO empresa = EmpresaDAO.get(cadastroVO.asBigDecimal("CODEMP"));
/*  33 */       DynamicVO cidade = CidadeDAO.get(parceiro.asBigDecimal("CODCID"));
/*  34 */       DynamicVO estado = EstadoDAO.get(cidade.asBigDecimal("UF"));
/*  35 */       DynamicVO bairro = BairroDAO.get(parceiro.asBigDecimal("CODBAI"));
/*  36 */       DynamicVO endereco = EnderecoDAO.get(parceiro.asBigDecimal("CODEND"));
/*  37 */       DynamicVO regiao = RegiaoDAO.get(parceiro.asBigDecimal("CODREG"));
/*  38 */       DynamicVO transportadora = ParceiroDAO.get((cadastroVO.asBigDecimal("CODPARCTRANSP") == null) ? new BigDecimal(0) : cadastroVO.asBigDecimal("CODPARCTRANSP"));
/*  39 */       String complemento = "";
/*  40 */       if (parceiro.asString("COMPLEMENTO") != null)
/*     */       {
/*  42 */         complemento = parceiro.asString("COMPLEMENTO");
/*     */       }
/*  44 */       String frete = "";
/*  45 */       if (cadastroVO.asString("CIF_FOB") != null)
/*     */       {
/*  47 */         frete = cadastroVO.asString("CIF_FOB");
/*     */       }
/*  49 */       json.append("\"CGCEMINF\":\"" + empresa.asString("CGC") + "\",\n");
/*  50 */       json.append("\"OBSPED\":\"\",\n");
/*  51 */       json.append("\"OBSROM\":\"REGIAO - " + regiao.asString("NOMEREG").toString() + "\",\n");
/*  52 */       json.append("\"NUMPEDCLI\":\"" + cadastroVO.asBigDecimal("NUNOTA").toString() + "\",\n");
/*  53 */       json.append("\"NUMPEDRCA\":\"\",\n");
/*  54 */       json.append("\"VLTOTPED\":\"" + cadastroVO.asBigDecimal("VLRNOTA").toString() + "\",\n");
/*  55 */       json.append("\"ECT_TPSERV\":\"\",\n");
/*  56 */       json.append("\"CGCDEST\":\"" + parceiro.asString("CGC_CPF") + "\",\n");
/*  57 */       json.append("\"IECDEST\":\"" + parceiro.asString("IDENTINSCESTAD") + "\",\n");
/*  58 */       json.append("\"NOMEDEST\":\"" + parceiro.asString("RAZAOSOCIAL") + "\",\n");
/*  59 */       json.append("\"CEPDEST\":\"" + parceiro.asString("CEP") + "\",\n");
/*  60 */       json.append("\"UFDEST\":\"" + estado.asString("UF") + "\",\n");
/*  61 */       json.append("\"IBGEMUNDEST\":\"" + cidade.asBigDecimal("CODMUNFIS").toString() + "\",\n");
/*  62 */       json.append("\"MUN_DEST\":\"" + cidade.asString("NOMECID").toString() + "\",\n");
/*  63 */       json.append("\"BAIR_DEST\":\"" + bairro.asString("NOMEBAI").toString() + "\",\n");
/*  64 */       json.append("\"LOGR_DEST\":\"" + endereco.asString("NOMEEND").toString() + "\",\n");
/*  65 */       json.append("\"NUM_DEST\":\"" + parceiro.asString("NUMEND").toString() + "\",\n");
/*  66 */       json.append("\"COMP_DEST\":\"" + complemento + "\",\n");
/*  67 */       json.append("\"TP_FRETE\":\"" + frete + "\",\n");
/*  68 */       json.append("\"CODVENDEDOR\":\"" + cadastroVO.asBigDecimal("CODVEND").toString() + "\",\n");
/*  69 */       json.append("\"NOMEVENDEDOR\":\"" + vendedor.asString("APELIDO").toString() + "\",\n");
/*  70 */       json.append("\"DTINCLUSAOERP\":\"" + TimeUtils.clearTime(cadastroVO.asTimestamp("DTNEG")).toLocalDateTime().format(FORMATTER) + "\",\n");
/*  71 */       json.append("\"DTLIBERACAOERP\":\"" + TimeUtils.clearTime(cadastroVO.asTimestamp("DTNEG")).toLocalDateTime().format(FORMATTER) + "\",\n");
/*  72 */       json.append("\"DTPREV_ENT_SITE\":\"\",\n");
/*  73 */       json.append("\"EMAILRASTRO\":\"\",\n");
/*  74 */       json.append("\"DDDRASTRO\":\"\",\n");
/*  75 */       json.append("\"TELRASTRO\":\"\",\n");
/*  76 */       json.append("\"NUMNF\": \"\",\n");
/*  77 */       json.append("\"SERIENF\": \"\",\n");
/*  78 */       json.append("\"DTEMINF\": \"\",\n");
/*  79 */       json.append("\"VLTOTALNF\": \"\",\n");
/*  80 */       json.append("\"CGC_TRP\":\"" + transportadora.asString("CGC_CPF") + "\",\n");
/*  81 */       json.append("\"UF_TRP\": \"\",\n");
/*  82 */       json.append("\"CDBLQ_CLG\": \"\",\n");
/*  83 */       json.append("\"PRIORIDADE\": \"\",\n");
/*  84 */       json.append("\"COD_CARGA\":\"" + regiao.asString("NOMEREG").toString() + "\",\n");
/*  85 */       json.append("\"ETQCLIZPLBASE64\": \"\",\n");
/*  86 */       json.append("\"ITENS\": [");
/*  87 */       String queryPk = "NUNOTA=" + cadastroVO.asBigDecimalOrZero("NUNOTA").toString();
/*  88 */       FinderWrapper f = new FinderWrapper("ItemNota", queryPk);
/*  89 */       EntityFacade dwf = EntityFacadeFactory.getDWFFacade();
/*  90 */       Collection<PersistentLocalEntity> rPLES = dwf.findByDynamicFinder(f);
/*  91 */       for (PersistentLocalEntity rPLE : rPLES) {
/*  92 */         EntityVO rEVO = rPLE.getValueObject();
/*  93 */         DynamicVO rVO = (DynamicVO)rEVO;
/*  94 */         json.append("{\n");
/*  95 */         json.append("\"NUMSEQ\":\"" + rVO.asBigDecimal("SEQUENCIA").toString() + "\",\n");
/*  96 */         json.append("\"CODPROD\":\"" + rVO.asBigDecimal("CODPROD").toString() + "\",\n");
/*  97 */         json.append("\"QTPROD\":\"" + rVO.asBigDecimal("QTDNEG").toString() + "\"\n");
/*  98 */         json.append("},\n");
/*     */       } 
/* 100 */       json.append("]");
/* 101 */       json.append("}");
/* 102 */       json.append("}");
/* 103 */       service.setBody(json.toString());
/* 104 */       service.setMethod("POST");
/* 105 */       service.setUri(uri);
/* 106 */       String response = service.fire();
/* 107 */       FilaDAO.setPayload(seqFila, json.toString());
/* 108 */       FilaDAO.setResponse(seqFila, response);
/* 109 */       JSONObject respObject = new JSONObject(response);
/* 110 */       if (respObject.has("COD_REJ_DOC")) {
/* 111 */         FilaDAO.update(seqFila, "E", null);
/* 112 */         FilaDAO.updateStatus(cadastroVO.asBigDecimalOrZero("NUNOTA"), "E");
/*     */       } else {
/* 114 */         FilaDAO.update(seqFila, "S", null);
/* 115 */         FilaDAO.updateStatus(cadastroVO.asBigDecimalOrZero("NUNOTA"), "S");
/* 116 */         NotaPedidoDAO.updateStatusSeparacao(cadastroVO.asBigDecimalOrZero("NUNOTA"), "P");
/*     */       } 
/* 118 */       if (respObject.has("CORPEM_WS_ERRO")) {
/* 119 */         throw new Exception(respObject.getString("CORPEM_WS_ERRO"));
/*     */       }
/*     */     }
/* 122 */     catch (Exception e) {
/* 123 */       e.printStackTrace();
/* 124 */       throw new Exception(e.getMessage());
/*     */     } 
/*     */   }
/*     */   
/*     */   public static void sendDev(DynamicVO cadastroVO, BigDecimal seqFila) throws Exception {
/*     */     try {
/* 130 */       DynamicVO configVO = ConfiguracaoDAO.get();
/* 131 */       String uri = configVO.asString("URL");
/* 132 */       CallService service = new CallService();
/* 133 */       StringBuilder json = new StringBuilder();
/* 134 */       json.append("{");
/* 135 */       json.append("\"CORPEM_ERP_DOC_SAI\": {\n");
/* 136 */       json.append("\"CGCCLIWMS\":\"" + configVO.asString("CNPJ") + "\",\n");
/* 137 */       DynamicVO parceiro = ParceiroDAO.get(cadastroVO.asBigDecimal("CODPARC"));
/* 138 */       DynamicVO vendedor = VendedorDAO.get(cadastroVO.asBigDecimal("CODVEND"));
/* 139 */       DynamicVO empresa = EmpresaDAO.get(cadastroVO.asBigDecimal("CODEMP"));
/* 140 */       DynamicVO cidade = CidadeDAO.get(parceiro.asBigDecimal("CODCID"));
/* 141 */       DynamicVO estado = EstadoDAO.get(cidade.asBigDecimal("UF"));
/* 142 */       DynamicVO bairro = BairroDAO.get(parceiro.asBigDecimal("CODBAI"));
/* 143 */       DynamicVO endereco = EnderecoDAO.get(parceiro.asBigDecimal("CODEND"));
/* 144 */       DynamicVO regiao = RegiaoDAO.get(parceiro.asBigDecimal("CODREG"));
/* 145 */       String complemento = "";
/* 146 */       if (parceiro.asString("COMPLEMENTO") != null)
/*     */       {
/* 148 */         complemento = parceiro.asString("COMPLEMENTO");
/*     */       }
/* 150 */       String frete = "";
/* 151 */       if (cadastroVO.asString("CIF_FOB") != null)
/*     */       {
/* 153 */         frete = cadastroVO.asString("CIF_FOB");
/*     */       }
/* 155 */       json.append("\"CGCEMINF\":\"" + empresa.asString("CGC") + "\",\n");
/* 156 */       json.append("\"OBSPED\":\"\",\n");
/* 157 */       json.append("\"OBSROM\":\"REGIAO - " + regiao.asString("NOMEREG").toString() + "\",\n");
/* 158 */       json.append("\"NUMPEDCLI\":\"" + cadastroVO.asBigDecimal("NUNOTA").toString() + new String("DEVOLUCAO") + "\",\n");
/* 159 */       json.append("\"NUMPEDRCA\":\"\",\n");
/* 160 */       json.append("\"VLTOTPED\":\"" + cadastroVO.asBigDecimal("VLRNOTA").toString() + "\",\n");
/* 161 */       json.append("\"ECT_TPSERV\":\"\",\n");
/* 162 */       json.append("\"CGCDEST\":\"" + parceiro.asString("CGC_CPF") + "\",\n");
/* 163 */       json.append("\"IECDEST\":\"" + parceiro.asString("IDENTINSCESTAD") + "\",\n");
/* 164 */       json.append("\"NOMEDEST\":\"" + parceiro.asString("RAZAOSOCIAL") + "\",\n");
/* 165 */       json.append("\"CEPDEST\":\"" + parceiro.asString("CEP") + "\",\n");
/* 166 */       json.append("\"UFDEST\":\"" + estado.asString("UF") + "\",\n");
/* 167 */       json.append("\"IBGEMUNDEST\":\"" + cidade.asBigDecimal("CODMUNFIS").toString() + "\",\n");
/* 168 */       json.append("\"MUN_DEST\":\"" + cidade.asString("NOMECID").toString() + "\",\n");
/* 169 */       json.append("\"BAIR_DEST\":\"" + bairro.asString("NOMEBAI").toString() + "\",\n");
/* 170 */       json.append("\"LOGR_DEST\":\"" + endereco.asString("NOMEEND").toString() + "\",\n");
/* 171 */       json.append("\"NUM_DEST\":\"" + parceiro.asString("NUMEND").toString() + "\",\n");
/* 172 */       json.append("\"COMP_DEST\":\"" + complemento + "\",\n");
/* 173 */       json.append("\"TP_FRETE\":\"" + frete + "\",\n");
/* 174 */       json.append("\"CODVENDEDOR\":\"" + cadastroVO.asBigDecimal("CODVEND").toString() + "\",\n");
/* 175 */       json.append("\"NOMEVENDEDOR\":\"" + vendedor.asString("APELIDO").toString() + "\",\n");
/* 176 */       json.append("\"DTINCLUSAOERP\":\"" + TimeUtils.clearTime(cadastroVO.asTimestamp("DTNEG")).toLocalDateTime().format(FORMATTER) + "\",\n");
/* 177 */       json.append("\"DTLIBERACAOERP\":\"" + TimeUtils.clearTime(cadastroVO.asTimestamp("DTNEG")).toLocalDateTime().format(FORMATTER) + "\",\n");
/* 178 */       json.append("\"DTPREV_ENT_SITE\":\"\",\n");
/* 179 */       json.append("\"EMAILRASTRO\":\"\",\n");
/* 180 */       json.append("\"DDDRASTRO\":\"\",\n");
/* 181 */       json.append("\"TELRASTRO\":\"\",\n");
/* 182 */       json.append("\"NUMNF\": \"\",");
/* 183 */       json.append("\"SERIENF\": \"\",");
/* 184 */       json.append("\"DTEMINF\": \"\",");
/* 185 */       json.append("\"VLTOTALNF\": \"\",");
/* 186 */       json.append("\"CGC_TRP\": \"\",");
/* 187 */       json.append("\"UF_TRP\": \"\",");
/* 188 */       json.append("\"CDBLQ_CLG\": \"\",");
/* 189 */       json.append("\"PRIORIDADE\": \"\",");
/* 190 */       json.append("\"COD_CARGA\":\"" + regiao.asString("NOMEREG").toString() + "\",\n");
/* 191 */       json.append("\"ETQCLIZPLBASE64\": \"\",");
/* 192 */       json.append("\"ITENS\": [");
/* 193 */       String queryPk = "NUNOTA=" + cadastroVO.asBigDecimalOrZero("NUNOTA").toString();
/* 194 */       FinderWrapper f = new FinderWrapper("ItemNota", queryPk);
/* 195 */       EntityFacade dwf = EntityFacadeFactory.getDWFFacade();
/* 196 */       Collection<PersistentLocalEntity> rPLES = dwf.findByDynamicFinder(f);
/* 197 */       for (PersistentLocalEntity rPLE : rPLES) {
/* 198 */         EntityVO rEVO = rPLE.getValueObject();
/* 199 */         DynamicVO rVO = (DynamicVO)rEVO;
/* 200 */         json.append("{\n");
/* 201 */         json.append("\"NUMSEQ\":\"" + rVO.asBigDecimal("SEQUENCIA").toString() + "\",\n");
/* 202 */         json.append("\"CODPROD\":\"" + rVO.asBigDecimal("CODPROD").toString() + "\",\n");
/* 203 */         json.append("\"QTPROD\":\"" + rVO.asBigDecimal("QTDNEG").toString() + "\"\n");
/* 204 */         json.append("\"LOTFAB\":\"" + rVO.asString("CONTROLE").toString() + "\",\n");
/* 205 */         json.append("},\n");
/*     */       } 
/* 207 */       json.append("]");
/* 208 */       json.append("}");
/* 209 */       json.append("}");
/* 210 */       service.setBody(json.toString());
/* 211 */       service.setMethod("POST");
/* 212 */       service.setUri(uri);
/* 213 */       String response = service.fire();
/* 214 */       FilaDAO.setPayload(seqFila, json.toString());
/* 215 */       FilaDAO.setResponse(seqFila, response);
/* 216 */       JSONObject respObject = new JSONObject(response);
/* 217 */       NotaPedidoDAO.updateStatusSeparacao(cadastroVO.asBigDecimalOrZero("NUNOTA"), "P");
/* 218 */       if (respObject.has("CORPEM_WS_ERRO")) {
/* 219 */         throw new Exception(respObject.getString("CORPEM_WS_ERRO"));
/*     */       }
/*     */     }
/* 222 */     catch (Exception e) {
/* 223 */       e.printStackTrace();
/* 224 */       throw new Exception(e.getMessage());
/*     */     } 
/*     */   }
/*     */   
/*     */   public static void sendCan(BigDecimal nunota, BigDecimal seqFila) throws Exception {
/*     */     try {
/* 230 */       DynamicVO configVO = ConfiguracaoDAO.get();
/* 231 */       String uri = configVO.asString("URL");
/* 232 */       CallService service = new CallService();
/* 233 */       StringBuilder json = new StringBuilder();
/* 234 */       json.append("{");
/* 235 */       json.append("\"CORPEM_ERP_CANC_PED\": {\n");
/* 236 */       json.append("\"CGCCLIWMS\":\"" + configVO.asString("CNPJ") + "\",\n");
/* 237 */       json.append("\"NUMPEDCLI\":\"" + nunota.toString() + "\",\n");
/* 238 */       json.append("}");
/* 239 */       json.append("}");
/* 240 */       service.setBody(json.toString());
/* 241 */       service.setMethod("POST");
/* 242 */       service.setUri(uri);
/* 243 */       String response = service.fire();
/* 244 */       FilaDAO.setPayload(seqFila, json.toString());
/* 245 */       FilaDAO.setResponse(seqFila, response);
/* 246 */       JSONObject respObject = new JSONObject(response);
/* 247 */       if (respObject.has("CORPEM_WS_ERRO")) {
/* 248 */         throw new Exception(respObject.getString("CORPEM_WS_ERRO"));
/*     */       }
/*     */     }
/* 251 */     catch (Exception e) {
/* 252 */       e.printStackTrace();
/* 253 */       throw new Exception(e.getMessage());
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\services\PedidoService.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */