package service;

import java.sql.SQLException;

import dao.UserDAO;
import model.User;

public class Userservice {
	public static Integer saveUser(User user) {
		try {
			if (UserDAO.isExits(user.getEmail())) {
				return 1;
			} else {
				UserDAO.saveUser(user);
				return 0;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

}
