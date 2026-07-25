package web.sistemaAluguelImovel.formatter;

import java.math.BigDecimal;
import java.util.Locale;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class BigDecimalFormatter extends NumberFormatter<BigDecimal> {

	// private static final Logger logger = LoggerFactory.getLogger(BigDecimalFormatter.class);

	private Environment env;

	public BigDecimalFormatter(Environment env) {
		this.env = env;
	}

	@Override
	public String pattern(Locale locale) {
		// logger.trace("Entrou no método pattern");
		String padrao = env.getProperty("bigdecimal.format", "#,##0.00");
		// logger.debug("Pattern: {} usado para o locale: {}", padrao, locale);
		return padrao;
	}

}