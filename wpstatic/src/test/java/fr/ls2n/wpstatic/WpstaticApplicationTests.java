package fr.ls2n.wpstatic;

import fr.ls2n.wpstatic.engine.ExportEngine;
import fr.ls2n.wpstatic.engine.legacy.LegacyExportEngineAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class WpstaticApplicationTests {

	@Test
	void startsWithOneLegacyEngineAndNoAutomaticCsvBatch(@Autowired ApplicationContext context) {
		assertInstanceOf(LegacyExportEngineAdapter.class, context.getBean(ExportEngine.class));
		assertTrue(context.getBeansOfType(ConsoleRunner.class).isEmpty());
	}

}
