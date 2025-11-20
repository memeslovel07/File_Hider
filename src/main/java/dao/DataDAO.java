package dao;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import db.MyConnection;
import model.Data;

public class DataDAO {

	public static List<Data> getAllFiles(String email) throws SQLException {
		Connection connection = MyConnection.getConnection();
		PreparedStatement ps = connection.prepareStatement("select * from data where email='" + email + "'");
		ResultSet rs = ps.executeQuery();
		List<Data> files = new ArrayList<>();
		while (rs.next()) {
			int id = rs.getInt(1);
			String name = rs.getString(2);
			String path = rs.getString(3);
			files.add(new Data(id, name, path));
		}
		return files;
	}

	public static int hideFile(Data file) throws SQLException, IOException {
		Connection connection = MyConnection.getConnection();
		int ans;
		String path = file.getPath();
		if (path != null && path.startsWith("\"") && path.endsWith("\"")) {
			path = path.substring(1, path.length() - 1);
		}
		File f = new File(path);
		if (!f.exists() || !f.isFile()) {
			throw new FileNotFoundException("File not found: " + path);
		}

		try (FileInputStream fis = new FileInputStream(f);
				PreparedStatement ps = connection
						.prepareStatement("INSERT INTO data(name, email, path, bin_data) VALUES (?, ?, ?, ?)")) {

			ps.setString(1, file.getFilename());
			ps.setString(2, file.getEmail());
			ps.setString(3, path);

			ps.setBinaryStream(4, fis, (int) f.length()); // binary for varbinary(max)
			ans = ps.executeUpdate();
			fis.close();

		}

		f.delete();
		return ans;

	}

	public static void unhide(int id) throws SQLException, IOException {
		String selectSql = "SELECT path, bin_data FROM data WHERE id = ?";
		String deleteSql = "DELETE FROM data WHERE id = ?";

		// get connection (do not auto-commit so we can delete only after successful
		// write)
		try (Connection connection = MyConnection.getConnection()) {
			boolean previousAutoCommit = connection.getAutoCommit();
			try {
				connection.setAutoCommit(false);

				// select
				try (PreparedStatement ps = connection.prepareStatement(selectSql)) {
					ps.setInt(1, id);
					try (ResultSet rs = ps.executeQuery()) {
						if (!rs.next()) {
							throw new SQLException("No record found for id = " + id);
						}

						String path = rs.getString("path");
						if (path == null || path.trim().isEmpty()) {
							throw new IOException("Target path is null/empty for id = " + id);
						}

						// read binary stream
						try (InputStream in = rs.getBinaryStream("bin_data")) {
							if (in == null) {
								throw new IOException("No binary data found for id = " + id);
							}

							// Write to file (ensure parent directories exist)
							Path outPath = Paths.get(path);
							Files.createDirectories(outPath.getParent()); // no-op if parent is null or exists
							// overwrite if already exists; you can change this behavior
							try (OutputStream out = Files.newOutputStream(outPath, StandardOpenOption.CREATE,
									StandardOpenOption.TRUNCATE_EXISTING)) {
								byte[] buffer = new byte[8192];
								int len;
								while ((len = in.read(buffer)) != -1) {
									out.write(buffer, 0, len);
								}
								out.flush();
							}
						}
					}
				}

				// delete only after successful write
				try (PreparedStatement psDelete = connection.prepareStatement(deleteSql)) {
					psDelete.setInt(1, id);
					psDelete.executeUpdate();
				}

				connection.commit();
				System.out.println("done >> file restored and row deleted for id = " + id);
			} catch (Exception ex) {
				connection.rollback();
				throw ex;
			} finally {
				connection.setAutoCommit(previousAutoCommit);
			}
		}
	}
}
