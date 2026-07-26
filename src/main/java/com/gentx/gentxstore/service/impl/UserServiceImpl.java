package com.gentx.gentxstore.service.impl;

// import com.gentx.gentxstore.model.UserDtls;
// import com.gentx.gentxstore.repository.UserRepository;
// import com.gentx.gentxstore.service.UserService;
// import com.gentx.gentxstore.util.AppConstant;

// import java.sql.Date;
// import java.util.List;
// import java.util.Optional;

// import org.springframework.beans.factory.annotation.Autowired;
// // import org.springframework.security.crypto.bcrypt.BCrypt;
// // import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
// import org.springframework.stereotype.Service;
// import org.springframework.security.crypto.password.PasswordEncoder;


// @Service
// public class UserServiceImpl implements UserService {

//     @Autowired
//     private UserRepository userRepository;

//     @Autowired
//     private PasswordEncoder passwordEncoder;

//     @Override
//     public UserDtls saveUser(UserDtls user) {
//         user.setRole("ROLE_USER"); // Default role is set here
//         user.setIsEnable(true);
//         user.setAccountNonLocked(true);  // Set default value

//         String encodedPassword = passwordEncoder.encode(user.getPassword());
//         user.setPassword(encodedPassword);
//         return userRepository.save(user);
//     }

//     @Override
//     public UserDtls getUserByEmail(String email) {

//         return userRepository.findByEmail(email);
//     }

//     @Override
//     public List<UserDtls> getUsers(String role) {

//         return userRepository.findByRole(role);
//     }

//     @Override
//     public Boolean updateAccountStatus(Integer id, Boolean status) {

//         Optional<UserDtls> findByUsers = userRepository.findById(id);

//         if (findByUsers.isPresent()) {
            
//             UserDtls userDtls = findByUsers.get();
//             userDtls.setIsEnable(status);
//             userRepository.save(userDtls);
//             return true;
//         }
//         return false;
//     }

//     @Override
//     public void increaseFailedAttempt(UserDtls user) {

//         int attempt = user.getFailedAttempt() + 1;
//         user.setFailedAttempt(attempt);
//         userRepository.save(user);
//     }

    
//     @Override
//     public boolean unlockAccountTimeExpired(UserDtls user) {

//         long lockTime = user.getLockTime().getTime();
//         long unLockTime = lockTime + AppConstant.UNLOCK_DURATION_TIME;
//         long currentTime = System.currentTimeMillis();

//         if (unLockTime<currentTime) {

//             user.setAccountNonLocked(true);
//             user.setFailedAttempt(0);
//             user.setLockTime(null);
//             userRepository.save(user);
//             return true;
//         }
//         return false;
        
//     }

//     @Override
//     public void userAccountLock(UserDtls user) {

//         user.setAccountNonLocked(false);
//         user.setLockTime(new Date(System.currentTimeMillis()));
//         userRepository.save(user);

        
//     }
     
//     @Override
//     public void resetAttempt(int userId) {

        
//     }

    
// }

import com.gentx.gentxstore.model.UserDtls;
import com.gentx.gentxstore.repository.UserRepository;
import com.gentx.gentxstore.service.UserService;
import com.gentx.gentxstore.util.AppConstant;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDtls saveUser(UserDtls user) {
        user.setRole("ROLE_USER"); // Default role is set here
        user.setIsEnable(true);
        user.setAccountNonLocked(true);
        user.setFailedAttempt(0);
        user.setLockTime(null);
        user.setAccountNonLocked(true);  // Set default value

        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);
        return userRepository.save(user);
    }

    @Override
    public UserDtls getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public List<UserDtls> getUsers(String role) {
        return userRepository.findByRole(role);
    }

    @Override
    public Boolean updateAccountStatus(Integer id, Boolean status) {
        Optional<UserDtls> findByUsers = userRepository.findById(id);

        if (findByUsers.isPresent()) {
            UserDtls userDtls = findByUsers.get();
            userDtls.setIsEnable(status);
            userRepository.save(userDtls);
            return true;
        }
        return false;
    }

    @Override
    public void increaseFailedAttempt(UserDtls user) {
        int attempt = user.getFailedAttempt() + 1;
        user.setFailedAttempt(attempt);
        userRepository.save(user);
    }

    @Override
    public boolean unlockAccountTimeExpired(UserDtls user) {
        if (user.getLockTime() == null) {
            return false;  // Account is not locked
        }

        LocalDateTime lockTime = user.getLockTime();
        LocalDateTime unlockTime = lockTime.plusMinutes(AppConstant.UNLOCK_DURATION_TIME / 60000);  // Add unlock duration

        LocalDateTime currentTime = LocalDateTime.now();

        if (unlockTime.isBefore(currentTime)) {
            // Unlock the account if the time has passed
            user.setAccountNonLocked(true);
            user.setFailedAttempt(0); // Reset failed attempts
            user.setLockTime(null); // Reset lock time
            userRepository.save(user);
            return true;
        }

        return false; // Account is still locked
    }

    @Override
    public void userAccountLock(UserDtls user) {
        user.setAccountNonLocked(false);
        user.setLockTime(LocalDateTime.now());  // Store current local date and time
        userRepository.save(user);
    }

    @Override
    public void resetAttempt(int userId) {
        // Implement logic to reset failed attempts if needed
    }
}


