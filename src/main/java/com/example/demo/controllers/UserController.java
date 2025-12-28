package com.example.demo.controllers;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.Services.UserService;
import com.example.demo.dtos.LoginDto;
import com.example.demo.dtos.UserDto;
import com.example.demo.entities.Book;
import com.example.demo.entities.Genre;
import com.example.demo.entities.User;
import com.example.demo.entities.UserBookHistory;
import com.example.demo.payloadResponse.LoginMessage;
import com.example.demo.repositories.BookRepository;
import com.example.demo.repositories.UserBookHistoryRepository;
import com.example.demo.repositories.UserRepository;
import com.fazecast.jSerialComm.SerialPort;

@RestController
@CrossOrigin(origins = "http://localhost:5173", maxAge = 3600)
@RequestMapping("api/v1/user")
public class UserController {
    
	private static long user_id;
	
    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private UserBookHistoryRepository userBookHistoryRepository;

    @PostMapping("/save")
    public ResponseEntity<String> saveUser(@RequestBody UserDto userDto) {
        // Check if the name is at least 6 characters
        System.out.println("Save user method triggered!");
        if (!userService.isValidEmail(userDto.email)) {
            return ResponseEntity.badRequest().body("Invalid email address");
        }
        if (!userService.isValidAge(Integer.parseInt(userDto.age))) {
            return ResponseEntity.badRequest().body("Invalid age. It must be an integer between 15 and 80.");
        }
        // Check if the email already exists
        if (userService.emailExists(userDto.email)) {
            return ResponseEntity.badRequest().body("Email already exists");
        }
        // Check if the password meets the requirements
        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        if (!userDto.password.matches(passwordRegex)) {
            return ResponseEntity.badRequest().body("Invalid password. Please meet the password requirements.");
        }
        // Save the user
        String id = userService.addUser(userDto);
        return ResponseEntity.ok(id);
    }
    
    // @PostMapping(path = "/login")
    // public ResponseEntity<?> loginEmployee(@RequestBody LoginDto loginDto) {  
    //     LoginMessage loginResponse = userService.loginUser(loginDto);
    //     return ResponseEntity.ok(loginResponse);
    // }

    @PostMapping(path = "/login")
public ResponseEntity<?> loginEmployee(@RequestBody LoginDto loginDto) {
    User user = userRepository.findByEmail(loginDto.email);
    // Check if the user exists
    if (userService.userExists(loginDto) && user.isEanbled == true) {
        LoginMessage loginResponse = userService.loginUser(loginDto);
        Map<String, Object> response = new HashMap<>();
        response.put("user", user);
        response.put("loginResponse", loginResponse);
        user_id = user.id;
        return ResponseEntity.ok(loginResponse);
    } else {
        // User not found, return an appropriate response
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
    }
}
    
    @GetMapping(path = "/getUser/{id}")
    public ResponseEntity<Optional<User>> getUser(@PathVariable String id){

        long int_id = Integer.parseInt(id);
        var user = userRepository.findById(int_id);

        return ResponseEntity.ok(user);
    }
    
    @GetMapping(path = "/getUser")
    public ResponseEntity<Iterable<User>> getUsers() {
        		
		var result = userRepository.findAll();

		if(result != null)
		{
			return ResponseEntity.ok(result);
		}
		return null;
    }

    @GetMapping(path = "/getFullName/{id}")
    public ResponseEntity<Optional<User>> getFullName(@PathVariable String id){

        long int_id = Integer.parseInt(id);
        var user = userRepository.findById(int_id);

        if(user != null){
            return ResponseEntity.ok(user);
        }

        return ResponseEntity.notFound().build();
    }

    @GetMapping(path = "/getGenres/{id}")
    public ResponseEntity<List<Genre>> getGenres(@PathVariable String id){

        long int_id = Integer.parseInt(id);
        var user = userRepository.findById(int_id);

        if(user != null){
            return ResponseEntity.ok(user.get().preferredGenre);
        }

        return ResponseEntity.notFound().build();
    }

    	@GetMapping("/reservedBooks/{userId}")
	public ResponseEntity<Iterable<Book>> getReservedBooks(@PathVariable String userId) {
		try {
			long userId_long = Long.parseLong(userId);

			Optional<User> optionalUser = userRepository.findById(userId_long);
			if (optionalUser.isPresent()) {
				User user = optionalUser.get();
				List<Book> reservedBooks = bookRepository.findByUserIDAndIsReserved(user,true);

				return ResponseEntity.ok(reservedBooks);
			} else {
				return ResponseEntity.notFound().build();
			}
		} catch (NumberFormatException e) {
			return ResponseEntity.badRequest().build();
		}
	}

    @GetMapping("/deadline/{userId}")
    public ResponseEntity<String> getDeadlinePass(@PathVariable String userId) {
        try {
            long userId_long = Long.parseLong(userId);
            Optional<User> optional = userRepository.findById(userId_long);
            System.out.println("user: "+optional.get().firstName);

            if (optional.isPresent()) {
                User user = optional.get();
                List<Book> passed = bookRepository.findOverdueBook(LocalDate.now(), user);

                StringBuilder sb = new StringBuilder();

                for (Book b : passed) {
                    System.out.println("book: "+b.name);
                    sb.append(b.name).append("\n");
                }

                System.out.println("sb: " + sb.toString());
                return ResponseEntity.ok(sb.toString());
            } else {
                return ResponseEntity.noContent().build();
            }
        } catch (NumberFormatException e) {
            // Handle invalid user ID format
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/borrowedBooks/{userId}")
	public ResponseEntity<Iterable<Book>> getBorrowedBooks(@PathVariable String userId) {
		try {
			long userId_long = Long.parseLong(userId);

			Optional<User> optionalUser = userRepository.findById(userId_long);
			if (optionalUser.isPresent()) {
				User user = optionalUser.get();
				List<Book> borrowedBooks = bookRepository.findByUserIDAndIsBorrowed(user, true);

				return ResponseEntity.ok(borrowedBooks);
			} else {
				return ResponseEntity.notFound().build();
			}
		} catch (NumberFormatException e) {
			return ResponseEntity.badRequest().build();
		}
	}
    
    @PatchMapping("/extendBookDeadline/{bookId}")
    public ResponseEntity<String> extendDeadline(@PathVariable String bookId) {
        try {
            
            long bookId_long = Long.parseLong(bookId);

            
            Optional<Book> optionalBook = bookRepository.findById(bookId_long);

            if (optionalBook.isPresent()) {
              
                Book book = optionalBook.get();

                // Check if the user has already extended the deadline three times
                if (book.ExtendedTimes == 3) {
                    return ResponseEntity.badRequest().body("You have reached the maximum number of deadline extensions for this book.");
                }

                // Extend the deadline by 14 days
                LocalDate newDueDate = book.dueDate.plusDays(14);
                book.dueDate = (newDueDate);

                // Increment the extendedTimes counter
                book.ExtendedTimes = (book.ExtendedTimes + 1);

                // Save the updated book entity to the database
                bookRepository.save(book);

                return ResponseEntity.ok("Deadline extended successfully to: " + book.dueDate);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body("Invalid book ID format.");
        }
    }

    public String getMethodName(@RequestParam String param) {
        return new String();
    }

        @GetMapping(value="/confirm-account")
        public ResponseEntity<?> confirmUserAccount(@RequestParam("token")String confirmationToken) {
            return userService.confirmEmail(confirmationToken);
        }
        
        // @GetMapping("/data")
        // public ResponseEntity<Optional<User>> getData() {
        //     SerialPort serialPort = SerialPort.getCommPort("COM6");
        //     serialPort.setBaudRate(9600);
        //     serialPort.openPort();

        //     long startTime = System.currentTimeMillis();
        //     long timeout = 30000; // Set a timeout of 30 seconds

        //     // Wait for 5 seconds before starting to check for data
        //     try {
        //         Thread.sleep(10000);
        //     } catch (InterruptedException e) {
        //         e.printStackTrace();
        //     }

        //     while (true) {
        //         if (serialPort.bytesAvailable() > 0) {
        //             byte[] buffer = new byte[serialPort.bytesAvailable()];
        //             serialPort.readBytes(buffer, buffer.length);

        //             // Convert the byte array to a readable string
        //             String receivedData = new String(buffer).trim();

        //             // Split the received data into lines
        //             String[] lines = receivedData.split("\n");

        //             // Extract the integer part from the first line that contains an integer
        //             long userId = 0; // Default value if no integer is found
        //             for (String line : lines) {
        //                 try {
        //                     userId = Integer.parseInt(line.trim());
        //                     break; // Stop searching after finding the first integer
        //                 } catch (NumberFormatException ignored) {
        //                     // Ignore non-integer lines
        //                 }
        //             }

        //             serialPort.closePort();
        //             if (userId != 0) {
        //                 var user = userRepository.findById(userId);
        //                 return ResponseEntity.ok(user);
        //             } else {
        //                 return ResponseEntity.ok(null);
        //             }
        //         }

        //         // Check for timeout
        //         if (System.currentTimeMillis() - startTime > timeout) {
        //             serialPort.closePort(); // Close the serial port
        //             return ResponseEntity.ok(null);
        //         }

        //         try {
        //             Thread.sleep(100);
        //         } catch (InterruptedException e) {
        //             e.printStackTrace();
        //         }
        //     }
        // }
    
        
    @PatchMapping(value = "/data", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<StringBuilder> getDataAndBorrowBooks(@RequestBody List<String> ids) {
        SerialPort serialPort = SerialPort.getCommPort("COM6");
        serialPort.setBaudRate(9600);
        serialPort.openPort();

        long startTime = System.currentTimeMillis();
        long timeout = 30000; // Set a timeout of 30 seconds

        // Wait for 5 seconds before starting to check for data
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        while (true) {
            if (serialPort.bytesAvailable() > 0) {
                byte[] buffer = new byte[serialPort.bytesAvailable()];
                serialPort.readBytes(buffer, buffer.length);

                // Convert the byte array to a readable string
                String receivedData = new String(buffer).trim();

                // Split the received data into lines
                String[] lines = receivedData.split("\n");

                // Extract the integer part from the first line that contains an integer
                long userId = 0; // Default value if no integer is found
                for (String line : lines) {
                    try {
                        userId = Integer.parseInt(line.trim());
                        break; // Stop searching after finding the first integer
                    } catch (NumberFormatException ignored) {
                        // Ignore non-integer lines
                    }
                }

                serialPort.closePort();
                if (userId != 0) {
                    Optional<User> optionalUser = userRepository.findById(userId);

                    if (optionalUser.isPresent()) {
                        User user = optionalUser.get();
                        List<Book> borrowedBooks = new ArrayList<>();
                        StringBuilder messageBuilder = new StringBuilder();

                        for (String id : ids) {
                            long id_long = Long.parseLong(id);
                            var book = bookRepository.findById(id_long).orElse(null);

                            if ((book != null && !book.isReserved && !book.isBorrowed) || (book != null && !book.isBorrowed && book.isReserved && book.userID.equals(user))) {
                                if (user.NumberOfBorrowedBooks == 3) {
                                    messageBuilder.append("Can't borrow ").append(book.name).append(" because you already borrowed 3 books!");
                                    break;
                                }
                                book.userID = user;
                                book.isBorrowed = true;
                                book.issueDate = LocalDate.now();
                                LocalDate dueDate = LocalDate.now().plusDays(14);
                                book.dueDate = dueDate;
                                bookRepository.save(book);
                                borrowedBooks.add(book);
                                if (book.isReserved)
                                    book.isReserved = false;
                                bookRepository.save(book);
                                messageBuilder.append(book.name).append(" is borrowed successfully ").append("\n");
                                user.NumberOfBorrowedBooks = user.NumberOfBorrowedBooks + 1;
                                userRepository.save(user);

                                // Save data in user_book_history table
                                UserBookHistory historyEntry = new UserBookHistory();
                                historyEntry.user = user;
                                historyEntry.book = book;
                                historyEntry.borrowDate = LocalDate.now();
                                userBookHistoryRepository.save(historyEntry);

                            } else {
                                if (book != null) {
                                    messageBuilder.append("'").append(book.name).append("' is already ");
                                    if (book.isReserved) {
                                        messageBuilder.append("reserved by another user.");
                                    } else {
                                        messageBuilder.append("borrowed by another user.");
                                    }
                                    messageBuilder.append("\n");
                                } else {
                                    messageBuilder.append("The book with ID ").append(id).append(" does not exist.").append("\n");
                                }
                            }
                        }

                        return ResponseEntity.ok(messageBuilder);
                    } else {
                        return ResponseEntity.notFound().build();
                    }
                } else {
                    return ResponseEntity.badRequest().build();
                }
            }

            // Check for timeout
            if (System.currentTimeMillis() - startTime > timeout) {
                serialPort.closePort(); // Close the serial port
                return ResponseEntity.ok(new StringBuilder("Timeout: No data received from the serial port."));
            }

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
       
    // @GetMapping("/data")
        // public ResponseEntity<Optional<User>> getData() throws UnsupportedEncodingException {
        //     SerialPort serialPort = SerialPort.getCommPort("COM6");
        //     serialPort.setBaudRate(9600);
        //     serialPort.openPort();
    
        //     long startTime = System.currentTimeMillis();
        //     long timeout = 30000; // Set a timeout of 30 seconds
    
        //     // Wait for 5 seconds before starting to check for data
        //     try {
        //         Thread.sleep(10000);
        //     } catch (InterruptedException e) {
        //         e.printStackTrace();
        //     }
    
        //     while (true) {
        //         if (serialPort.bytesAvailable() > 0) {
        //             byte[] buffer = new byte[serialPort.bytesAvailable()];
        //             serialPort.readBytes(buffer, buffer.length);
    
        //             // Convert the byte array to a readable string
        //             String receivedData = new String(buffer).trim();
    
        //             // Split the received data into lines
        //             String[] lines = receivedData.split("\n");
    
        //             // Extract the integer part from the first line that contains an integer
        //             long userId = 0; // Default value if no integer is found
        //             for (String line : lines) {
        //                 try {
        //                     userId = Integer.parseInt(line.trim());
        //                     break; // Stop searching after finding the first integer
        //                 } catch (NumberFormatException ignored) {
        //                     // Ignore non-integer lines
        //                 }
        //             }
    
        //             // Query the database for the user
        //             Optional<User> user = userRepository.findById(userId);
    
        //             // Prepare the response to be sent back to Arduino
        //             String response;
        //             if (user.isPresent()) {
        //                 response = "User found: " + user.get().getId(); // Modify according to your User class
        //             } else {
        //                 response = "User not found";
        //             }
    
        //             // Send the response back to Arduino
        //             byte[] responseBytes = response.getBytes("UTF-8");
        //             serialPort.writeBytes(responseBytes, responseBytes.length);
    
        //             serialPort.closePort();
        //             return ResponseEntity.ok(user);
        //         }
    
        //         // Check for timeout
        //         if (System.currentTimeMillis() - startTime > timeout) {
        //             serialPort.closePort(); // Close the serial port
        //             return ResponseEntity.ok(null);
        //         }
    
        //         try {
        //             Thread.sleep(100);
        //         } catch (InterruptedException e) {
        //             e.printStackTrace();
        //         }
        //     }
        // }

    @RequestMapping(method = RequestMethod.OPTIONS)
public ResponseEntity<?> handleOptions() {
    return ResponseEntity.ok().build();
}
    public static long getUserId() {
        // Your logic to get or calculate the userId
        return user_id;
    }

        @PatchMapping(path = "/update")
public String updateUser(@RequestBody UserDto userDto) {
    String updatedUserName = userService.updateUser(userDto);
    return updatedUserName;
}

}
