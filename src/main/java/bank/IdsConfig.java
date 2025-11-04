package bank;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class IdsConfig {
    @Bean("accountIds")   public IdGenerator accountIds()   { return new SequenceIdGenerator(); }
    @Bean("categoryIds")  public IdGenerator categoryIds()  { return new SequenceIdGenerator(); }
    @Bean("operationIds") public IdGenerator operationIds() { return new SequenceIdGenerator(); }
}
