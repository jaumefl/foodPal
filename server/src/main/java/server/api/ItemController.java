package server.api;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import commons.Item;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    @PostMapping("/")
    public ResponseEntity<Item> packageItem(@RequestBody Item item ) {
        if (item.weight<1) {
            return ResponseEntity.badRequest().build ();
        }
        var newType = "Packaged: " + item.type ;
        var newWeight = item.weight + 10;
        var newItem = new Item ( newType , newWeight );
        return ResponseEntity.ok(newItem);

    }
}