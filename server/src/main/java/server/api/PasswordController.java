package server.api;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import server.Main;

@Controller
@RequestMapping("/api/password")
public class PasswordController {

    /**
     * Returns the adminCtrl password inside a ResponseEntity
     *
     * @return ResponseEntitiy with
     */
    @GetMapping("")
    public ResponseEntity<String> getPassword() {
        return ResponseEntity.ok(Main.getPasswordCode());
    }
}
