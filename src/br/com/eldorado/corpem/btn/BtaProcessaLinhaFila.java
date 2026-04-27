/*    */ package br.com.eldorado.corpem.btn;
/*    */ 
/*    */ import br.com.eldorado.corpem.dao.FilaDAO;
/*    */ import br.com.eldorado.corpem.dao.NotaPedidoDAO;
/*    */ import br.com.eldorado.corpem.dao.ProdutoDAO;
/*    */ import br.com.eldorado.corpem.services.NFCompraService;
/*    */ import br.com.eldorado.corpem.services.NFVendaService;
/*    */ import br.com.eldorado.corpem.services.PedidoService;
/*    */ import br.com.eldorado.corpem.services.ProdutoService;
/*    */ import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
/*    */ import br.com.sankhya.extensions.actionbutton.ContextoAcao;
/*    */ import br.com.sankhya.extensions.actionbutton.Registro;
/*    */ import java.math.BigDecimal;
/*    */ 
/*    */ public class BtaProcessaLinhaFila
/*    */   implements AcaoRotinaJava
/*    */ {
/*    */   public void doAction(ContextoAcao contextoAcao) throws Exception {
/* 19 */     Registro[] registros = contextoAcao.getLinhas();
/* 20 */     int processadas = 0;
/* 21 */     int erros = 0;
/*    */     
/* 23 */     for (Registro linha : registros) {
/* 24 */       if (!registroValido(linha)) {
/* 25 */         contextoAcao.mostraErro("Acao permitida apenas para TIPINT=OUT e STATUS diferente de S.");
/*    */         
/*    */         return;
/*    */       } 
/*    */       try {
/* 30 */         processarLinha(linha);
/* 31 */         processadas++;
/* 32 */       } catch (Exception e) {
/* 33 */         erros++;
/* 34 */         tratarErro(linha, e.getMessage());
/* 35 */         e.printStackTrace();
/*    */       } 
/*    */     } 
/*    */     
/* 39 */     contextoAcao.setMensagemRetorno("Processamento finalizado. Sucesso: " + processadas + ", Erros: " + erros + ".");
/*    */   }
/*    */   
/*    */   private boolean registroValido(Registro linha) {
/* 43 */     String tipint = String.valueOf(linha.getCampo("TIPINT"));
/* 44 */     String status = String.valueOf(linha.getCampo("STATUS"));
/* 45 */     return ("OUT".equalsIgnoreCase(tipint) && !"S".equalsIgnoreCase(status));
/*    */   }
/*    */   
/*    */   private void processarLinha(Registro linha) throws Exception {
/* 49 */     String cadastro = String.valueOf(linha.getCampo("CADASTRO"));
/* 50 */     BigDecimal idFila = toBigDecimal(linha.getCampo("ID"));
/* 51 */     BigDecimal codigo = toBigDecimal(linha.getCampo("CODIGO"));
/*    */     
/* 53 */     switch (cadastro) {
/*    */       case "TGFPRO":
/* 55 */         ProdutoService.send(ProdutoDAO.get(codigo), idFila);
/* 56 */         FilaDAO.update(idFila, "S", "Sucesso!");
/*    */         return;
/*    */       case "NF_COMPRA":
/* 59 */         NFCompraService.send(NotaPedidoDAO.get(codigo), idFila);
/* 60 */         FilaDAO.update(idFila, "S", "Sucesso!");
/*    */         return;
/*    */       case "PEDIDO":
/* 63 */         PedidoService.send(NotaPedidoDAO.get(codigo), idFila);
/* 64 */         FilaDAO.update(idFila, "S", "Sucesso!");
/*    */         return;
/*    */       case "NF_VENDA":
/* 67 */         NFVendaService.send(NotaPedidoDAO.get(codigo), idFila);
/* 68 */         FilaDAO.update(idFila, "S", null);
/* 69 */         FilaDAO.updateStatus(codigo, "S");
/*    */         return;
/*    */     } 
/* 72 */     throw new Exception("Cadastro nao suportado: " + cadastro);
/*    */   }
/*    */ 
/*    */   
/*    */   private void tratarErro(Registro linha, String mensagem) throws Exception {
/* 77 */     String cadastro = String.valueOf(linha.getCampo("CADASTRO"));
/* 78 */     BigDecimal idFila = toBigDecimal(linha.getCampo("ID"));
/* 79 */     BigDecimal codigo = toBigDecimal(linha.getCampo("CODIGO"));
/*    */     
/* 81 */     if (idFila != null) {
/* 82 */       FilaDAO.update(idFila, "E", mensagem);
/*    */     }
/*    */     
/* 85 */     if (codigo != null && ("NF_COMPRA".equalsIgnoreCase(cadastro) || "PEDIDO"
/* 86 */       .equalsIgnoreCase(cadastro) || "NF_VENDA"
/* 87 */       .equalsIgnoreCase(cadastro))) {
/* 88 */       FilaDAO.updateStatus(codigo, "E");
/*    */     }
/*    */   }
/*    */   
/*    */   private BigDecimal toBigDecimal(Object valor) {
/* 93 */     if (valor instanceof BigDecimal) {
/* 94 */       return (BigDecimal)valor;
/*    */     }
/* 96 */     if (valor == null) {
/* 97 */       return null;
/*    */     }
/* 99 */     return new BigDecimal(valor.toString());
/*    */   }
/*    */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\btn\BtaProcessaLinhaFila.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */