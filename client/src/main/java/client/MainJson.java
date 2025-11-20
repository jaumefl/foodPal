package client ;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper ;
import commons.Item;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;

public class MainJson {
    public static void main ( String [] args ) throws JsonProcessingException{
        var i = new Item ( " Cucumber " , 350);
        var requestBody = Entity.entity (i , MediaType.APPLICATION_JSON);
        var response = ClientBuilder.newClient()
                .target ( "http://localhost:8080/api/items/" )
                .request (MediaType.APPLICATION_JSON)
                .post (requestBody);
        if ( response.getStatus() == 200) {
            Item i2 = response.readEntity ( Item.class );
            System.out.println ( i2 );
        } else {
            System.out.println ( response.getStatusInfo().getReasonPhrase());
        }
        //Item i2 = response.readEntity(Item.class);
        //System.out.println (i2);
    }
}