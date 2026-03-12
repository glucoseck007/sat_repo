package co.fm.common.framework.util;

import org.hibernate.HibernateException;
import org.hibernate.MappingException;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.id.IdentifierGenerator;
import org.hibernate.service.ServiceRegistry;
import org.hibernate.type.Type;

import javax.persistence.Query;
import java.io.Serializable;
import java.util.Map;
import java.util.Properties;

public class CustomIdGenerator implements IdentifierGenerator {

    private static final int ID_LENGTH = 7;
    private String prefix;

    @Override
    public void configure(Type type, Properties params, ServiceRegistry serviceRegistry) throws MappingException {
        this.prefix = params.getProperty("prefix");
        if (this.prefix == null) {
            throw new MappingException("Prefix cannot be empty in IdGenerator!");
        }
    }

    @Override
    public Serializable generate(SharedSessionContractImplementor session, Object object) {
        String queryStr = "SELECT MAX(e.id) FROM " + object.getClass().getSimpleName() + " e WHERE e.id LIKE :prefix";
        Query query = session.createQuery(queryStr);
        query.setParameter("prefix", prefix + "%");
        String lastId = (String) query.getSingleResult();

        int newIdNumber = 1;
        if (lastId != null) {
            String numberPart = lastId.substring(prefix.length());
            newIdNumber = Integer.parseInt(numberPart) + 1;
        }

        return prefix + String.format("%0" + ID_LENGTH + "d", newIdNumber);
    }
}

