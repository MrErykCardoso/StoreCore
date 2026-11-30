package abstract_classes;
import interfaces.Authenticable;
import static service.UtilityFunctions.print;

/**Classe abstrata para aplicação de herança sobre modelos de usuários colaboradores da loja gerenciada pelo sistema StoreCore. @author @MrErykCardoso.*/
public abstract class Collaborator extends Person implements Authenticable{
    //Herança: Herda atributos e métodos de Person;
    //Polimorfismo: Adiciona novos dados caracteristicos e sobrescreve métodos de acordo com a necessidade;

    private String auth;
    private String position;
    private int hierarchy;
    private double wage;

    //Dois contructors, um com id e outro sem, um para criação (o banco é encaregado de criar id) outro para consulta respectivamente).
    //Constructos e funções get/set são públicas e acessíveis para todas as outras classes, porém os atributos são privados para garantir a segurança.
    public Collaborator(String name, String cpf, String email, String phoneNumber, String auth, String position, int hierarchy, double wage){
        super(name, cpf, email, phoneNumber);
        this.auth = auth;
        this.position = position;
        this.hierarchy = hierarchy;
        this.wage = wage;
    }
    public Collaborator(String id, String name, String cpf, String email, String phoneNumber, String auth, String position, int hierarchy, double wage){
        super(id, name, cpf, email, phoneNumber);
        this.auth = auth;
        this.position = position;
        this.hierarchy = hierarchy;
        this.wage = wage;
    }

    public String getAuth(){
        return this.auth;
    }
    public String getPosition(){
        return this.position;
    }
    public int getHierarchy(){
        return this.hierarchy;
    }
    public double getWage(){
        return this.wage;
    }

    public void setAuth(String auth){
        this.auth = auth;
    }
    public void setPosition(String position){
        this.position = position;
    }
    public void setHierarchy(int hierarchy){
        this.hierarchy = hierarchy;
    }
    public void setWage(double wage){
        this.wage = wage;
    }

    //Interface Authenticable
    public boolean authenticate(String auth){
        return this.getAuth().equals(auth);
    }

    @Override
    public void printInf(){
        super.printInf();
        
        print("----- Informações de colaborador; -----");
        print("AUTENTICAÇÃO: " + this.auth + ";");
        print("POSIÇÃO: " + this.position + ";");
        print("HIERARQUIA: " + this.hierarchy + ";");
        print("SALÁRIO: " + this.wage + ";");
    }

}
