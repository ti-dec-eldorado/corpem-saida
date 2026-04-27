/*     */ package br.com.eldorado.corpem.cronjobs;
/*     */ 
/*     */ import br.com.eldorado.corpem.dao.FilaDAO;
/*     */ import br.com.eldorado.corpem.dao.NotaPedidoDAO;
/*     */ import br.com.eldorado.corpem.dao.ProdutoDAO;
/*     */ import br.com.eldorado.corpem.services.NFCompraService;
/*     */ import br.com.eldorado.corpem.services.NFVendaService;
/*     */ import br.com.eldorado.corpem.services.PedidoService;
/*     */ import br.com.eldorado.corpem.services.ProdutoService;
/*     */ import br.com.sankhya.jape.EntityFacade;
/*     */ import br.com.sankhya.jape.core.JapeSession;
/*     */ import br.com.sankhya.jape.dao.JdbcWrapper;
/*     */ import br.com.sankhya.jape.sql.NativeSql;
/*     */ import br.com.sankhya.modelcore.util.EntityFacadeFactory;
/*     */ import com.sankhya.util.JdbcUtils;
/*     */ import java.sql.ResultSet;
/*     */ import java.sql.SQLException;
/*     */ import org.cuckoo.core.ScheduledAction;
/*     */ import org.cuckoo.core.ScheduledActionContext;
/*     */ 
/*     */ 
/*     */ public class ACTFilaIntegracao
/*     */   implements ScheduledAction
/*     */ {
/*     */   public void onTime(ScheduledActionContext context) {
/*  26 */     JdbcWrapper jdbc = null;
/*  27 */     JapeSession.SessionHandle hnd = null;
/*  28 */     EntityFacade dwfEntityFacade = EntityFacadeFactory.getDWFFacade();
/*  29 */     NativeSql sql = null;
/*  30 */     ResultSet rs = null;
/*     */     try {
/*  32 */       hnd = JapeSession.open();
/*  33 */       jdbc = dwfEntityFacade.getJdbcWrapper();
/*  34 */       jdbc.openSession();
/*  35 */       sql = new NativeSql(jdbc);
/*  36 */       String query = "select *\nfrom (SELECT * \nFROM AD_CPMFDI \nWHERE STATUS IN ('P') and tipint = 'OUT')\nwhere ROWNUM <= 1 ";
/*     */ 
/*     */ 
/*     */ 
/*     */       
/*  41 */       sql.appendSql(query);
/*  42 */       rs = sql.executeQuery();
/*     */       
/*  44 */       while (rs.next()) {
/*  45 */         switch (rs.getString("CADASTRO")) {
/*     */           case "TGFPRO":
/*  47 */             sincronizaProduto(rs);
/*     */ 
/*     */           
/*     */           case "PEDIDO":
/*  51 */             sincronizaPedido(rs);
/*     */ 
/*     */ 
/*     */           
/*     */           case "NF_COMPRA":
/*  56 */             sincronizaNFCompra(rs);
/*     */ 
/*     */ 
/*     */           
/*     */           case "NF_VENDA":
/*  61 */             sincronizaVenda(rs);
/*     */         } 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */       
/*     */       } 
/*  86 */     } catch (Exception e1) {
/*  87 */       e1.printStackTrace();
/*     */     } finally {
/*  89 */       JdbcUtils.closeResultSet(rs);
/*  90 */       NativeSql.releaseResources(sql);
/*  91 */       JdbcWrapper.closeSession(jdbc);
/*  92 */       JapeSession.close(hnd);
/*     */     } 
/*     */   }
/*     */   
/*     */   private void sincronizaProduto(ResultSet rs) throws SQLException, Exception {
/*     */     try {
/*  98 */       ProdutoService.send(ProdutoDAO.get(rs.getBigDecimal("CODIGO")), rs.getBigDecimal("ID"));
/*  99 */       FilaDAO.update(rs.getBigDecimal("ID"), "S", "Sucesso!");
/* 100 */     } catch (Exception e) {
/* 101 */       FilaDAO.update(rs.getBigDecimal("ID"), "E", e.getMessage());
/*     */       
/* 103 */       e.printStackTrace();
/*     */     } 
/*     */   }
/*     */   
/*     */   private void sincronizaNFCompra(ResultSet rs) throws SQLException, Exception {
/*     */     try {
/* 109 */       NFCompraService.send(NotaPedidoDAO.get(rs.getBigDecimal("CODIGO")), rs.getBigDecimal("ID"));
/* 110 */       FilaDAO.update(rs.getBigDecimal("ID"), "S", "Sucesso!");
/*     */     }
/* 112 */     catch (Exception e) {
/* 113 */       FilaDAO.update(rs.getBigDecimal("ID"), "E", e.getMessage());
/* 114 */       FilaDAO.updateStatus(rs.getBigDecimal("CODIGO"), "E");
/* 115 */       e.printStackTrace();
/*     */     } 
/*     */   }
/*     */   
/*     */   private void sincronizaPedido(ResultSet rs) throws SQLException, Exception {
/*     */     try {
/* 121 */       PedidoService.send(NotaPedidoDAO.get(rs.getBigDecimal("CODIGO")), rs.getBigDecimal("ID"));
/* 122 */       FilaDAO.update(rs.getBigDecimal("ID"), "S", "Sucesso!");
/*     */     }
/* 124 */     catch (Exception e) {
/* 125 */       FilaDAO.update(rs.getBigDecimal("ID"), "E", e.getMessage());
/* 126 */       FilaDAO.updateStatus(rs.getBigDecimal("CODIGO"), "E");
/* 127 */       e.printStackTrace();
/*     */     } 
/*     */   }
/*     */   
/*     */   private void sincronizaVenda(ResultSet rs) throws SQLException, Exception {
/*     */     try {
/* 133 */       NFVendaService.send(NotaPedidoDAO.get(rs.getBigDecimal("CODIGO")), rs.getBigDecimal("ID"));
/* 134 */       FilaDAO.update(rs.getBigDecimal("ID"), "S", null);
/* 135 */       FilaDAO.updateStatus(rs.getBigDecimal("CODIGO"), "S");
/* 136 */     } catch (Exception e) {
/* 137 */       FilaDAO.update(rs.getBigDecimal("ID"), "E", e.getMessage());
/* 138 */       FilaDAO.updateStatus(rs.getBigDecimal("CODIGO"), "E");
/* 139 */       e.printStackTrace();
/*     */     } 
/*     */   }
/*     */   
/*     */   private void sincronizaDevTerc(ResultSet rs) throws SQLException, Exception {
/*     */     try {
/* 145 */       NFCompraService.sendDev(NotaPedidoDAO.get(rs.getBigDecimal("CODIGO")), rs.getBigDecimal("ID"));
/* 146 */       FilaDAO.update(rs.getBigDecimal("ID"), "S", null);
/* 147 */       FilaDAO.updateStatus(rs.getBigDecimal("CODIGO"), "S");
/* 148 */     } catch (Exception e) {
/* 149 */       FilaDAO.update(rs.getBigDecimal("ID"), "E", e.getMessage());
/* 150 */       FilaDAO.updateStatus(rs.getBigDecimal("CODIGO"), "E");
/* 151 */       e.printStackTrace();
/*     */     } 
/*     */   }
/*     */   
/*     */   private void sincronizaDevProp(ResultSet rs) throws SQLException, Exception {
/*     */     try {
/* 157 */       NFCompraService.sendDev(NotaPedidoDAO.get(rs.getBigDecimal("CODIGO")), rs.getBigDecimal("ID"));
/* 158 */       FilaDAO.update(rs.getBigDecimal("ID"), "S", null);
/* 159 */       FilaDAO.updateStatus(rs.getBigDecimal("CODIGO"), "S");
/* 160 */     } catch (Exception e) {
/* 161 */       FilaDAO.update(rs.getBigDecimal("ID"), "E", e.getMessage());
/* 162 */       FilaDAO.updateStatus(rs.getBigDecimal("CODIGO"), "E");
/* 163 */       e.printStackTrace();
/*     */     } 
/*     */   }
/*     */   
/*     */   private void sincronizaDevCom(ResultSet rs) throws SQLException, Exception {
/*     */     try {
/* 169 */       PedidoService.sendDev(NotaPedidoDAO.get(rs.getBigDecimal("CODIGO")), rs.getBigDecimal("ID"));
/* 170 */       FilaDAO.update(rs.getBigDecimal("ID"), "S", null);
/* 171 */       FilaDAO.updateStatus(rs.getBigDecimal("CODIGO"), "S");
/* 172 */     } catch (Exception e) {
/* 173 */       FilaDAO.update(rs.getBigDecimal("ID"), "E", e.getMessage());
/* 174 */       FilaDAO.updateStatus(rs.getBigDecimal("CODIGO"), "E");
/* 175 */       e.printStackTrace();
/*     */     } 
/*     */   }
/*     */   
/*     */   private void sincronizaCancPed(ResultSet rs) throws SQLException, Exception {
/*     */     try {
/* 181 */       PedidoService.sendCan(rs.getBigDecimal("CODIGO"), rs.getBigDecimal("ID"));
/* 182 */       FilaDAO.update(rs.getBigDecimal("ID"), "S", null);
/*     */     }
/* 184 */     catch (Exception e) {
/* 185 */       FilaDAO.update(rs.getBigDecimal("ID"), "E", e.getMessage());
/* 186 */       e.printStackTrace();
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\cronjobs\ACTFilaIntegracao.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */