package pl.edu.pl.demo;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class HelloController {
    @GetMapping("/hello")
    public String hello() {
        return "Witaj w Spring Boot!";
    }

    @GetMapping("/hello/{name}")
    public String hello(@PathVariable String name) {
        return "Witaj," + name + "!";
    }

    @GetMapping("/greet")
    public String greet(@RequestParam String name) {
        return "Witaj," + name + "!";
    }

    @GetMapping("info")
    public AppInfo getInfo() {
        return new AppInfo("Michał Antosiewicz", "SpringBoot 4.0.3", "1.0.0");
    }
}
