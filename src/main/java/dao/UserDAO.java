package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import db.MyConnection;
import model.User;

public class UserDAO {
	public static boolean isExits(String email) throws SQLException {
		Connection connection = MyConnection.getConnection();
		PreparedStatement ps = connection.prepareStatement("select email from users where email='" + email + "'");
		ResultSet rs = ps.executeQuery();

		if (rs.next()) {
			String gmail = rs.getString(1);
			if (gmail.equals(email)) {
				return true;
			}
		}
		return false;
	}

	public static int saveUser(User user) throws SQLException {
		Connection connection = MyConnection.getConnection();
		PreparedStatement ps = connection.prepareStatement(
				"insert into  users(name,email) values('" + user.getName() + "','" + user.getEmail() + "')");
		return ps.executeUpdate();

	}

}
