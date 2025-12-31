package org.swamedia.apincentrum.handlers;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.synapse.MessageContext;
import org.apache.synapse.SynapseException;
import org.apache.synapse.commons.json.JsonUtil;
import org.apache.synapse.core.axis2.Axis2MessageContext;
import org.apache.synapse.mediators.AbstractMediator;
import org.json.JSONObject;

public class EncryptPayloadHandler extends AbstractMediator{
    private String secretKey;

	private static final Log log = LogFactory.getLog(EncryptPayloadHandler.class);

	@Override
	public boolean mediate(MessageContext messageContext) {
	    try {
	        org.apache.axis2.context.MessageContext axis2MessageContext =
	                ((Axis2MessageContext) messageContext).getAxis2MessageContext();

	        if (JsonUtil.hasAJsonPayload(axis2MessageContext)) {
	            String jsonPayload = JsonUtil.jsonPayloadToString(axis2MessageContext);
	            log.info("Outgoing request received. Start encrypting payload : " + jsonPayload);

	            // Enkripsi payload asli
	            String encryptedPayload = EncryptionHelper.encrypt(jsonPayload, secretKey);

	            // Bungkus jadi JSON baru { "encryptedPayload": "xxxx" }
	            JSONObject encryptedObject = new JSONObject();
	            encryptedObject.put("encryptedPayload", encryptedPayload);

	            // Replace payload lama dengan yang baru
	            JsonUtil.getNewJsonPayload(axis2MessageContext, encryptedObject.toString(), true, true);

	            log.info("Payload encryption completed successfully.");
	        }
	        return true;

	    } catch (Exception e) {
	        log.error("Failed to encrypt payload. Reason: " + e.getMessage(), e);
	        throw new SynapseException("Failed to encrypt payload. Reason: " + e.getMessage());
	    }
	}


	public String getSecretKey() {
		return secretKey;
	}

	public void setSecretKey(String secretKey) {
		this.secretKey = secretKey;
	}


}
