package org.example.services;
import org.example.repositories.UserRepository;
/** Valida las cuentas de la simulación. */
public class AuthService {
    public String login(String user,String password){for(String line:new UserRepository().all()){String[] fields=line.split(";",-1);if(fields.length==3&&fields[0].equals(user)&&fields[1].equals(password))return fields[2];}return null;}
}
