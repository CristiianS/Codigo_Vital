package org.example.repositories;
import java.nio.file.*;
import java.io.*;
import java.util.*;
/** Lee las cuentas de demostración desde un archivo. */
public class UserRepository {
    public List<String> all(){try{Path file=Path.of("data","users.txt");Files.createDirectories(file.getParent());if(!Files.exists(file))Files.writeString(file,"admin;1234;Administrador\nrecepcion;1234;Recepcionista\n");return Files.readAllLines(file);}catch(IOException e){throw new IllegalStateException("No se pudo leer usuarios",e);}}
}
