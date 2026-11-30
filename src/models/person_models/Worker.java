package models.person_models;
import abstract_classes.Collaborator;
import interfaces.StockManager;
import interfaces.StockOperator;

public class Worker extends Collaborator implements StockOperator, StockManager{
    public Worker(String name, String cpf, String email, String phoneNumber, String auth, String position, int hierarchy, double wage){
        super(name, cpf, email, phoneNumber, auth, position, hierarchy, wage);
    }
    public Worker(String id, String name, String cpf, String email, String phoneNumber, String auth, String position, int hierarchy, double wage){
        super(id, name, cpf, email, phoneNumber, auth, position, hierarchy, wage);
    }

    //Interface StockManager
    public boolean canRegisterProduct(){
        return false;
    }
    public boolean canEditProduct(){
        return false;
    }
    public boolean canDeleteProduct(){
        return false;
    }


    //Interface StockOperator
    public boolean canRegisterEntry(){
        return true;
    }
    public boolean canRegisterExit(){
        return true;
    }
}
