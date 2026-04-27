/*     */ package br.com.eldorado.corpem.services;
/*     */ import br.com.eldorado.corpem.dao.ConfiguracaoDAO;
/*     */ import br.com.sankhya.jape.vo.DynamicVO;
/*     */ import java.io.BufferedReader;
/*     */ import java.io.IOException;
/*     */ import java.io.InputStream;
/*     */ import java.io.InputStreamReader;
/*     */ import java.io.OutputStream;
/*     */ import java.io.OutputStreamWriter;
/*     */ import java.net.HttpURLConnection;
/*     */ import java.net.URL;
/*     */ import java.util.zip.GZIPOutputStream;
/*     */ import org.apache.commons.io.input.CloseShieldInputStream;
/*     */ 
/*     */ public class CallService {
/*     */   private String uri;
/*     */   private String method;
/*     */   
/*     */   public String getUri() {
/*  20 */     return this.uri;
/*     */   }
/*     */   private String body; private boolean gzipEnabled = false;
/*     */   public void setUri(String uri) {
/*  24 */     this.uri = uri;
/*     */   }
/*     */   
/*     */   public String getMethod() {
/*  28 */     return this.method;
/*     */   }
/*     */   
/*     */   public void setMethod(String method) {
/*  32 */     this.method = method;
/*     */   }
/*     */   
/*     */   public String getBody() {
/*  36 */     return this.body;
/*     */   }
/*     */   
/*     */   public void setBody(String body) {
/*  40 */     this.body = body;
/*     */   }
/*     */   
/*     */   public void enableGzipCompression(boolean enabled) {
/*  44 */     this.gzipEnabled = enabled;
/*     */   }
/*     */ 
/*     */   
/*     */   public String fire() throws Exception {
/*  49 */     HttpURLConnection connection = null;
/*  50 */     BufferedReader reader = null;
/*     */ 
/*     */     
/*     */     try {
/*  54 */       StringBuffer responseContent = new StringBuffer();
/*     */       
/*  56 */       DynamicVO configVO = ConfiguracaoDAO.get();
/*     */       
/*  58 */       URL url = new URL(this.uri);
/*  59 */       connection = (HttpURLConnection)url.openConnection();
/*     */       
/*  61 */       connection.setRequestMethod(this.method);
/*  62 */       connection.setRequestProperty("Accept", "application/json");
/*  63 */       connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
/*  64 */       connection.setRequestProperty("Token_cp", configVO.asString("TOKEN"));
/*  65 */       connection.setConnectTimeout(30000);
/*  66 */       connection.setReadTimeout(30000);
/*  67 */       connection.setDoOutput(true);
/*  68 */       connection.setDoInput(true);
/*     */       
/*  70 */       if (this.gzipEnabled) {
/*  71 */         connection.setRequestProperty("Content-Encoding", "gzip");
/*     */       }
/*     */       
/*  74 */       if (this.body != null) {
/*     */         
/*  76 */         OutputStream os = connection.getOutputStream();
/*  77 */         if (this.gzipEnabled) {
/*  78 */           try (GZIPOutputStream gos = new GZIPOutputStream(os)) {
/*  79 */             gos.write(this.body.getBytes("UTF-8"));
/*  80 */             gos.finish();
/*     */           } 
/*     */         } else {
/*  83 */           try (OutputStreamWriter osw = new OutputStreamWriter(os, "UTF-8")) {
/*  84 */             osw.write(this.body);
/*  85 */             osw.flush();
/*     */           } 
/*     */         } 
/*     */       } 
/*     */       
/*  90 */       int status = connection.getResponseCode();
/*     */       
/*  92 */       if (status > 299) {
/*  93 */         CloseShieldInputStream closeShieldInputStream1 = new CloseShieldInputStream(connection.getErrorStream());
/*  94 */         reader = new BufferedReader(new InputStreamReader((InputStream)closeShieldInputStream1));
/*     */         String str;
/*  96 */         while ((str = reader.readLine()) != null) {
/*  97 */           responseContent.append(str);
/*     */         }
/*  99 */         throw new Exception(responseContent.toString());
/*     */       } 
/* 101 */       CloseShieldInputStream closeShieldInputStream = new CloseShieldInputStream(connection.getInputStream());
/* 102 */       reader = new BufferedReader(new InputStreamReader((InputStream)closeShieldInputStream, "UTF-8"));
/*     */       String line;
/* 104 */       while ((line = reader.readLine()) != null) {
/* 105 */         responseContent.append(line);
/*     */       }
/*     */ 
/*     */       
/* 109 */       return responseContent.toString();
/*     */     }
/* 111 */     catch (IOException e) {
/* 112 */       e.printStackTrace();
/*     */     } finally {
/* 114 */       if (reader != null) {
/*     */         try {
/* 116 */           reader.close();
/* 117 */         } catch (IOException e) {
/* 118 */           e.printStackTrace();
/*     */         } 
/*     */       }
/* 121 */       if (connection != null) {
/* 122 */         connection.disconnect();
/*     */       }
/*     */     } 
/* 125 */     return null;
/*     */   }
/*     */ }


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\services\CallService.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */