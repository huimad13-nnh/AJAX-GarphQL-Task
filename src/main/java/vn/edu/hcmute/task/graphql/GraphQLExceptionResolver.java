package vn.edu.hcmute.task.graphql;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindException;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;

// Đổi exception thành errors[].message dễ đọc; lỗi khác để mặc định (INTERNAL_ERROR, không lộ stacktrace).
@Component
public class GraphQLExceptionResolver extends DataFetcherExceptionResolverAdapter {

	@Override
	protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
		String message;
		if (ex instanceof IllegalArgumentException) message = ex.getMessage();
		else if (ex instanceof BindException) message = "Giá trị không hợp lệ cho tham số: "
				+ String.join(", ", env.getArguments().keySet());
		else if (ex instanceof DataIntegrityViolationException) message = "Dữ liệu vi phạm ràng buộc (trùng hoặc đang được tham chiếu)";
		else return null;
		return GraphqlErrorBuilder.newError(env).errorType(ErrorType.BAD_REQUEST).message(message).build();
	}
}
