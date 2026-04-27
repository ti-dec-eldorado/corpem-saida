package br.com.eldorado.corpem.events;

import br.com.sankhya.extensions.eventoprogramavel.EventoProgramavelJava;
import br.com.sankhya.jape.event.PersistenceEvent;
import br.com.sankhya.jape.event.TransactionContext;

public class EvtCabecalhoNotaPedido implements EventoProgramavelJava {
  public void afterInsert(PersistenceEvent event) throws Exception {}
  
  public void afterUpdate(PersistenceEvent event) throws Exception {}
  
  public void beforeUpdate(PersistenceEvent event) throws Exception {}
  
  public void afterDelete(PersistenceEvent event) throws Exception {}
  
  public void beforeCommit(TransactionContext event) throws Exception {}
  
  public void beforeDelete(PersistenceEvent event) throws Exception {}
  
  public void beforeInsert(PersistenceEvent event) throws Exception {}
}


/* Location:              C:\Users\pedro\Downloads\SNK-ELDORADO-CORPEM.jar!\br\com\eldorado\corpem\events\EvtCabecalhoNotaPedido.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */