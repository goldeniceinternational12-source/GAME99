package com.game99.api;
import java.security.SecureRandom;
import java.util.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api")
@CrossOrigin(origins={"http://localhost:5500","http://127.0.0.1:5500"},allowCredentials="true")
public class ApiController {
 private final UserRepository users; private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder(); private final SecureRandom random=new SecureRandom();
 public ApiController(UserRepository users){this.users=users;}
 public record RegisterRequest(@NotBlank @Size(min=2,max=80) String name,@Email @NotBlank String email,@NotBlank @Size(min=8,max=72) String password){}
 public record LoginRequest(@NotBlank String identifier,@NotBlank String password){}
 public record GuessRequest(@Min(1) @Max(5) int guess){}
 private User current(HttpSession session){Object id=session.getAttribute("uid");if(id==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Please log in.");return users.findById((Long)id).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Session expired."));}
 private Map<String,Object> profile(User u){return Map.of("id",u.id,"name",u.name,"email",u.email,"role",u.role,"demoPoints",u.demoPoints,"gamesPlayed",u.gamesPlayed);}
 @PostMapping("/auth/register") public Map<String,Object> register(@RequestBody RegisterRequest r,HttpSession s){
  if(users.existsByEmailIgnoreCase(r.email()))throw new ResponseStatusException(HttpStatus.CONFLICT,"An account with that email already exists.");
  User u=new User();u.name=r.name().trim();u.email=r.email().trim().toLowerCase();u.passwordHash=encoder.encode(r.password());users.save(u);s.setAttribute("uid",u.id);return profile(u);
 }
 @PostMapping("/auth/login") public Map<String,Object> login(@RequestBody LoginRequest r,HttpSession s){
  User u=users.findByEmailIgnoreCase(r.identifier().trim()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid login details."));
  if(!encoder.matches(r.password(),u.passwordHash))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid login details.");
  s.setAttribute("uid",u.id);return profile(u);
 }
 @GetMapping("/auth/me") public Map<String,Object> me(HttpSession s){return profile(current(s));}
 @PostMapping("/auth/logout") public Map<String,String> logout(HttpSession s){s.invalidate();return Map.of("message","Logged out.");}
 @PostMapping("/games/spin") public Map<String,Object> spin(HttpSession s){
  User u=current(s);int result=random.nextInt(10);long reward=result==0?25:result<4?5:0;u.demoPoints+=reward;u.gamesPlayed++;users.save(u);
  return Map.of("message",reward>0?"You won "+reward+" demo points!":"No points this time. Try again.","demoPoints",u.demoPoints,"reward",reward,"symbol",result);
 }
 @PostMapping("/games/guess") public Map<String,Object> guess(@RequestBody GuessRequest r,HttpSession s){
  User u=current(s);int answer=random.nextInt(5)+1;long reward=answer==r.guess()?10:0;u.demoPoints+=reward;u.gamesPlayed++;users.save(u);
  return Map.of("message",reward>0?"Correct! You earned 10 demo points.":"Not this time. The number was "+answer+".","demoPoints",u.demoPoints,"reward",reward);
 }
 @GetMapping("/admin/users") public Object adminUsers(HttpSession s){User u=current(s);if(!"ADMIN".equals(u.role))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Admin access required.");return users.findAll().stream().map(this::profile).toList();}
 @GetMapping("/status") public Map<String,String> status(){return Map.of("application","GAME99","status","running","stage","phase-2-demo");}
}
