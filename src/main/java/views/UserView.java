package views;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

import dao.DataDAO;
import model.Data;

public class UserView {
	Scanner sc = new Scanner(System.in);
	private String email;

	UserView(String email) {
		this.email = email;
	}

	public void home() throws SQLException {
		while (true) {
			System.out.println("welcome" + email);
			System.out.println("Press 1 to Show Hidden Files");
			System.out.println("Press 2 to Hide files");
			System.out.println("Press 3 to unhide files");
			System.out.println("Press 0 to exit");
			int choice = Integer.parseInt(sc.nextLine()); // SAFER
			switch (choice) {
			case 1:
				try {
					List<Data> files = DataDAO.getAllFiles(email);
					System.out.println("ID - FILES");
					for (Data file : files) {
						System.out.println(file.getId() + "-" + file.getFilename());

					}
				} catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				break;
			case 2:
				System.out.println("Enter File Path:");
				String Path = sc.nextLine();
				File f = new File(Path);
				Data file = new Data(0, f.getName(), Path, email);
				try {
					DataDAO.hideFile(file);
				} catch (SQLException | IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				break;
			case 3:
				List<Data> files = DataDAO.getAllFiles(email);
				System.out.println("ID - FILES");
				for (Data file1 : files) {
					System.out.println(file1.getId() + "-" + file1.getFilename());
				}
				System.out.println("Enter the id to unhide");
				int id=Integer.parseInt(sc.nextLine());
				boolean isValidID=false;
				for(Data file1:files) {
					if(file1.getId()==id) {
						isValidID=true;
						break;
						
					}
				}
				if(isValidID) {
					try {
						DataDAO.unhide(id);
					} catch (SQLException | IOException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}else {
					System.out.println("wrong id");
				}
				break;
			case 0:
				System.exit(0);
			}
		}

	}
}
