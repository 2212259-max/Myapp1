package pk.edu.zab.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import pk.edu.zab.dao.UserDAO;
import pk.edu.zab.model.UserModel;

@SuppressWarnings("serial")
public class UserController extends HttpServlet {
    private String kase;
    private String username;
    private String password;
    private int userId;
    private String UserName;
    HttpSession session = null;

    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        kase = (String) request.getAttribute("kase");

        if (kase.equals("auth")) {
            session = request.getSession(false);

            if (session != null && session.getAttribute("UserName") != null) {
                request.getRequestDispatcher("/WEB-INF/jsps/user.welcome.jsp").forward(request, response);
            } else {
                username = request.getParameter("username");
                password = request.getParameter("password");
                System.out.println("ID pass: " + username);

                // Check user & pass
                UserDAO ud = new UserDAO();
                UserModel um = ud.checkUser(username, password);

                if (um != null && um.getUsername() != null) {
                    System.out.println("Valid user");
                    userId = um.getId();
                    UserName = um.getUsername();
                    System.out.println("userId: " + userId);

                    session = request.getSession();
                    session.setAttribute("UserName", UserName);

                    request.setAttribute("session", session);
                    request.getRequestDispatcher("/WEB-INF/jsps/user.welcome.jsp").forward(request, response);
                } else {
                    System.out.println("Not valid user");
                    request.setAttribute("message", "Invalid username or password");
                    request.getRequestDispatcher("/WEB-INF/jsps/user.login.jsp").forward(request, response);
                }
            }
        }

        else if ("signup".equals(kase)) {
            session = request.getSession(false);
            if (session != null && session.getAttribute("UserName") != null) {
                request.getRequestDispatcher("/WEB-INF/jsps/user.welcome.jsp").forward(request, response);
            } else {
                request.getRequestDispatcher("/WEB-INF/jsps/user.signup.jsp").forward(request, response);
            }
        }

        else if ("register".equals(kase)) {
            username = request.getParameter("username");
            String email = request.getParameter("email");
            password = request.getParameter("password");
            String fname = request.getParameter("fname");

            if (username == null || username.isEmpty() ||
                    email == null || email.isEmpty() ||
                    password == null || password.isEmpty()) {
                request.setAttribute("message", "All fields are required!");
                request.getRequestDispatcher("/WEB-INF/jsps/user.signup.jsp").forward(request, response);
                return;
            }

            UserModel newUser = new UserModel();
            newUser.setUsername(username);
            newUser.setEmail(email);
            newUser.setPassword(password);
            if (fname != null && !fname.isEmpty()) {
                newUser.setFname(fname);
            }

            UserDAO ud = new UserDAO();
            boolean success = ud.addUser(newUser);

            if (success) {
                // Use redirect instead of forward to change the URL
                session = request.getSession();
                session.setAttribute("signupMessage", "Signup successful! Please login.");
                response.sendRedirect(request.getContextPath() + "/user/login");
            } else {
                request.setAttribute("message", "Signup failed! Try again.");
                request.getRequestDispatcher("/WEB-INF/jsps/user.signup.jsp").forward(request, response);
            }
        }

        else if (kase.equals("login")) {
            System.out.println("Inside Login Case");
            session = request.getSession(false);
            if (session != null && session.getAttribute("UserName") != null) {
                request.getRequestDispatcher("/WEB-INF/jsps/user.welcome.jsp").forward(request, response);
            } else {
                // Retrieve the signup message if it exists
                String message = null;
                if (session != null) {
                    message = (String) session.getAttribute("signupMessage");
                    session.removeAttribute("signupMessage");
                }
                if (message != null) {
                    request.setAttribute("message", message);
                }
                request.getRequestDispatcher("/WEB-INF/jsps/user.login.jsp").forward(request, response);
            }
        }

        else if(kase.equals("setting")) {
            session = request.getSession(false);
            if(session != null && session.getAttribute("UserName") != null) {
                request.getRequestDispatcher("/WEB-INF/jsps/user.setting.jsp").forward(request, response);
            } else {
                request.getRequestDispatcher("/WEB-INF/jsps/user.login.jsp").forward(request, response);
            }
        }

        else if (kase.equals("list")) {
            session = request.getSession(false);
            if (session != null && session.getAttribute("UserName") != null) {
                UserDAO ud = new UserDAO();
                java.util.List<UserModel> userList = ud.getAllUsers();
                request.setAttribute("userList", userList);
                request.getRequestDispatcher("/WEB-INF/jsps/user.list.jsp").forward(request, response);
            } else {
                request.getRequestDispatcher("/WEB-INF/jsps/user.login.jsp").forward(request, response);
            }
        }

        else if (kase.equals("logout")) {
            session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect("login");
        }

        else {
            System.out.println("None of the UserController cases are fired");
        }

        System.out.println("User Controller End");
    }
}