package views;

import java.sql.SQLException;
import java.util.Scanner;

import dao.UserDAO;
import model.User;
import service.GenerateOTP;
import service.SendOTPService;
import service.Userservice;

public class Welcome {
	Scanner sc = new Scanner(System.in);

	public void welcomeScreen() {

		System.out.println("Press 1 to login");
		System.out.println("Press 2 to signup");
		System.out.println("Press 0 to exit");
		int choice = Integer.parseInt(sc.nextLine()); // SAFER
		switch (choice) {
		case 1:
			login();
			break;

		case 2:
			signup();
			break;

		case 0:
			System.exit(0);

		default:
			System.out.println("\n");
			System.out.println("press according given choice");
			break;
		}
	}

	private void login() {
		System.out.println("Welcome to login pannel");
		System.out.println("Enter gmail:");
		String email = sc.nextLine();
		try {
			if (UserDAO.isExits(email)) {
				String genotp = GenerateOTP.getOTP();
				SendOTPService.sendOTP(email, genotp);
				System.out.println("Enter OTP:");
				String otp = sc.nextLine();
				if (otp.equals(genotp)) {
					System.out.println("Welcome:");
					new UserView(email).home();
				} else {
					System.out.println("Wrong OTP");
				}

			} else {
				System.out.println("User Not Found:");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

	}

	private void signup() {
		System.out.println("Enter Name:");
		String name = sc.nextLine();
		System.out.println("Enter gmail:");
		String gmail = sc.nextLine();
		String genotp = GenerateOTP.getOTP();
		SendOTPService.sendOTP(gmail, genotp);
		System.out.println("Enter OTP:");
		String otp = sc.nextLine();
		if (otp.equals(genotp)) {
			User user = new User(name, gmail);
			int response = Userservice.saveUser(user);
			switch (response) {
			case 0:
				System.out.println("User Registered");
				break;

			case 1:
				System.out.println("User already exists:");
				break;
			}
		} else {
			System.out.println("Wrong OTP");
		}
	
	}

}
