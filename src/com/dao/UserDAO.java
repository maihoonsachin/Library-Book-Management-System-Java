package com.dao;

import com.models.User;
import com.models.Users;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;

import java.io.File;
import java.util.List;

public class UserDAO {
    private static final String USERS_XML_PATH = "WEB-INF/data/users.xml";
    private File usersFile;

    public UserDAO() {
        String realPath = getClass().getClassLoader().getResource("").getPath();
        if (realPath == null || realPath.isEmpty()) {
            realPath = System.getProperty("user.dir");
        }
        // For web application, we need to get the real path from servlet context
        // This will be set via setUsersFilePath method
        String basePath = realPath.replace("WEB-INF/classes", "");
        usersFile = new File(basePath, USERS_XML_PATH);
        
        // Create directory if it doesn't exist
        usersFile.getParentFile().mkdirs();
    }

    public void setUsersFilePath(String realPath) {
        if (realPath != null) {
            usersFile = new File(realPath, USERS_XML_PATH);
            usersFile.getParentFile().mkdirs();
        }
    }

    public User findByUsername(String username) {
        try {
            Users users = loadUsers();
            if (users != null && users.getUsers() != null) {
                for (User user : users.getUsers()) {
                    if (user.getUsername() != null && user.getUsername().equals(username)) {
                        return user;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private Users loadUsers() throws JAXBException {
        if (!usersFile.exists()) {
            return new Users();
        }
        JAXBContext jaxbContext = JAXBContext.newInstance(Users.class);
        Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
        return (Users) unmarshaller.unmarshall(usersFile);
    }

    public void saveUsers(Users users) throws JAXBException {
        JAXBContext jaxbContext = JAXBContext.newInstance(Users.class);
        Marshaller marshaller = jaxbContext.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        marshaller.marshal(users, usersFile);
    }
}

