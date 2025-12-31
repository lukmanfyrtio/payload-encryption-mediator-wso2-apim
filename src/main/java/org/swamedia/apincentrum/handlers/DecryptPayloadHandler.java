package org.swamedia.apincentrum.handlers;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.synapse.MessageContext;
import org.apache.synapse.SynapseException;
import org.apache.synapse.commons.json.JsonUtil;
import org.apache.synapse.core.axis2.Axis2MessageContext;
import org.apache.synapse.mediators.AbstractMediator;
import org.json.JSONObject;

public class DecryptPayloadHandler extends AbstractMediator {
    private String secretKey;

	private static final Log log = LogFactory.getLog(DecryptPayloadHandler.class);

	@Override
	public boolean mediate(MessageContext messageContext) {
		try {
			org.apache.axis2.context.MessageContext axis2MessageContext = ((Axis2MessageContext) messageContext)
					.getAxis2MessageContext();

			if (JsonUtil.hasAJsonPayload(axis2MessageContext) && JsonUtil.hasAJsonObject(axis2MessageContext)) {
				String jsonPayload = JsonUtil.jsonPayloadToString(axis2MessageContext);
				log.info("Incoming request received. Start processing payload : " + jsonPayload);

				JSONObject jsonObject = new JSONObject(jsonPayload);

				if (jsonObject.has("encryptedPayload")) {
					log.info("Payload contains 'encryptedPayload' field .");
					String decryptPayload = EncryptionHelper.decrypt(jsonObject.get("encryptedPayload").toString(),
							secretKey);
					JsonUtil.getNewJsonPayload(axis2MessageContext, decryptPayload, true, true);
				} else {
					log.info("Payload does not contain 'encryptedPayload' field.");
					throw new SynapseException("Payload does not contain 'encryptedPayload' field.");
				}

				log.info("Payload processing completed successfully.");
			}
			return true;

		} catch (Exception e) {
			log.error("Failed to process or decrypt payload. Reason: " + e.getMessage(), e);
			throw new SynapseException("Failed to process or decrypt payload. Reason: " + e.getMessage());
		}
	}

	public String getSecretKey() {
		return secretKey;
	}

	public void setSecretKey(String secretKey) {
		this.secretKey = secretKey;
	}

	
}
