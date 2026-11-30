package tn.esprit.autoloc.io;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RapportConsoleDecorator implements IRapport {

    private static final Logger logger = LoggerFactory.getLogger(RapportConsoleDecorator.class);

    private final IRapport rapport;

    public RapportConsoleDecorator(IRapport rapport) {
        this.rapport = rapport;
    }

    @Override
    public void ecrireEntete(String entete) {
        logger.info(entete);   // l'en-tête va sur la console
    }

    @Override
    public void ecrireTotal(double total) {
        rapport.ecrireTotal(total);   // le total est délégué
    }

    @Override
    public String getResultat() {
        return rapport.getResultat(); // retourne uniquement le total
    }
}