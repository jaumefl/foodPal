package server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Service;
import org.springframework.web.context.WebApplicationContext;

@Service
public class CounterService{
    private int count = 0;
    public int getAndIncrease(){
        return count++;
    }
    @Bean
    //@Scope(value = WebApplicationContext.SCOPE_SESSION,proxyMode = ScopedProxyMode.TARGET_CLASS )
    public CounterService getCounterService () {
        return new CounterService();
    }
}
