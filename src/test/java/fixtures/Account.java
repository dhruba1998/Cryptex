package fixtures;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Outside com.cryptex so the application never scans this test-only mapping.
@Entity
@Table(name = "fixture_account")
public class Account {
    @Id
    public Long id;
    public String email;
    public boolean active;
}
