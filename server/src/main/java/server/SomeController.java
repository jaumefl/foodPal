package server;

import commons.Name;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import server.database.NameRepository;

@Controller
@RequestMapping("/")
public class SomeController {
    private CounterService counter ;
    private NameRepository db;
    public SomeController(CounterService counter,NameRepository db ){
        this.counter = counter;
        this.db=db;
    }

    @GetMapping("/")
    @ResponseBody
    public String index() {
        return "Hello world! pls";
    }

    @GetMapping ("/name/{name}")
    @ResponseBody
    public String name ( @PathVariable ( "name" ) String name , @RequestParam( name="title",required=false) String title ) {
        var sb = new StringBuilder ( "Hello " );
        if ( title != null ) {
            sb.append(title).append(" ");
        }
        sb.append(name);
        sb.append('!');
        sb . append ( " You are visitor # " ). append(counter.getAndIncrease());

        var n = new Name();
        n.name = name ;
        db.save ( n );

        return sb.toString();
    }
}