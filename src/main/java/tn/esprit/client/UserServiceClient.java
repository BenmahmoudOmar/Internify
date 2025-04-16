package tn.esprit.client;

import tn.esprit.entities.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Optional;

@FeignClient(name = "user-service", url = "http://localhost:8081/SpringMVC/api/auth") // Specify base URL here
public interface UserServiceClient {

    @GetMapping("/ListUser")
    List<User> getList();

    @GetMapping("findById/{id}")
  Optional<User> findByUsername(@PathVariable("id") Long id);



}
