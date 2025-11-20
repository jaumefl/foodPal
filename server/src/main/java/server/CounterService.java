package server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Service;
import org.springframework.web.context.WebApplicationContext;

public class CounterService{
    private int count = 0;
    public int getAndIncrease(){
        return count++;
    }
}
