package com.calendarapp.ui;

import com.calendarapp.controller.AppController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Simple login and registration frame.
 */
public class LoginFrame extends JFrame {
    private AppController controller = new AppController();

    public LoginFrame() {
        setTitle("Calendar App - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400,250);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5,5,5,5);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField(15);
        JLabel passLabel = new JLabel("Password:");
        JPasswordField passField = new JPasswordField(15);

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");

        c.gridx = 0; c.gridy = 0; panel.add(userLabel,c);
        c.gridx = 1; panel.add(userField,c);
        c.gridx = 0; c.gridy = 1; panel.add(passLabel,c);
        c.gridx = 1; panel.add(passField,c);
        c.gridx = 0; c.gridy = 2; panel.add(loginBtn,c);
        c.gridx = 1; panel.add(registerBtn,c);

        add(panel);

        loginBtn.addActionListener((ActionEvent e)->{
            String user = userField.getText().trim();
            char[] pwd = passField.getPassword();
            if (user.isEmpty() || pwd.length==0) {
                JOptionPane.showMessageDialog(this,"Complete fields","Error",JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (controller.login(user,pwd)) {
                // clear password in memory
                passField.setText("");
                this.dispose();
                new CalendarFrame(controller);
            } else {
                JOptionPane.showMessageDialog(this,"Invalid credentials","Error",JOptionPane.ERROR_MESSAGE);
            }
        });

        registerBtn.addActionListener((ActionEvent e)->{
            String user = userField.getText().trim();
            char[] pwd = passField.getPassword();
            if (user.isEmpty() || pwd.length==0) {
                JOptionPane.showMessageDialog(this,"Complete fields","Error",JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (controller.register(user,pwd)) {
                JOptionPane.showMessageDialog(this,"Registered! You can login now.","Success",JOptionPane.INFORMATION_MESSAGE);
                passField.setText("");
            } else {
                JOptionPane.showMessageDialog(this,"User exists","Error",JOptionPane.ERROR_MESSAGE);
            }
        });

        setVisible(true);
    }
}
